package co.com.redeban.sqs.listener;

import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.api.mapper.PayoutMapper;
import co.com.redeban.s3.adapter.S3Adapter;
import co.com.redeban.sqs.listener.service.CsvProcessingService;
import co.com.redeban.usecase.payer.PayerUseCase;
import co.com.redeban.usecase.payer.log.LogMessages;
import co.com.redeban.usecase.payer.util.PayoutIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;


import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Slf4j
public class SQSProcessor implements Function<Message, Mono<Void>> {
    
    private final S3Adapter s3Adapter;
    private final CsvProcessingService csvProcessingService;
    private final PayerUseCase PayerUseCase;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> apply(Message message) {
        if (message == null) {
            log.warn("Received null message, skipping processing");
            return Mono.empty();
        }
        log.info(LogMessages.SQS_MESSAGE_PROCESSING.getTemplate(), message.messageId());
        
        return parseS3EventFromMessage(message)
            .flatMap(this::downloadAndProcessCsv)
            .flatMap(this::processPayer)
            .doOnSuccess(result -> log.info(LogMessages.SQS_CSV_PROCESSED_SUCCESS.getTemplate()))
            .doOnError(error -> log.error(LogMessages.SQS_CSV_PROCESSING_ERROR.getTemplate(), error))
            .then();
    }
    
    private Mono<String> parseS3EventFromMessage(Message message) {
        try {
            if (message == null || message.body() == null || message.body().trim().isEmpty()) {
                log.warn("Received null or empty message, skipping processing");
                return Mono.empty();
            }
            
            JsonNode messageBody = objectMapper.readTree(message.body());
            
            // Handle S3 event notification structure
            if (messageBody.has("Records")) {
                JsonNode records = messageBody.get("Records");
                if (records == null || records.size() == 0) {
                    log.warn("Records array is empty in S3 event, skipping processing");
                    return Mono.empty();
                }
                
                JsonNode record = records.get(0);
                if (record == null || !record.has("s3")) {
                    log.warn("Invalid S3 record structure, skipping processing");
                    return Mono.empty();
                }
                
                JsonNode s3 = record.get("s3");
                JsonNode bucket = s3.get("bucket");
                JsonNode object = s3.get("object");
                
                if (bucket == null || object == null) {
                    log.warn("Missing bucket or object in S3 event, skipping processing");
                    return Mono.empty();
                }
                
                JsonNode bucketName = bucket.get("name");
                JsonNode objectKey = object.get("key");
                
                if (bucketName == null || objectKey == null) {
                    log.warn("Missing bucket name or object key in S3 event, skipping processing");
                    return Mono.empty();
                }
                
                String bucketNameStr = bucketName.asText();
                String objectKeyStr = objectKey.asText();
                
                if (bucketNameStr == null || bucketNameStr.trim().isEmpty() || 
                    objectKeyStr == null || objectKeyStr.trim().isEmpty()) {
                    log.warn("Empty bucket name or object key, skipping processing");
                    return Mono.empty();
                }
                
                return Mono.just(bucketNameStr + "/" + objectKeyStr);
            }
            
            // Handle direct S3 path in message
            if (messageBody.has("s3Path")) {
                JsonNode s3PathNode = messageBody.get("s3Path");
                if (s3PathNode == null) {
                    log.warn("s3Path node is null, skipping processing");
                    return Mono.empty();
                }
                
                String s3Path = s3PathNode.asText();
                if (s3Path == null || s3Path.trim().isEmpty()) {
                    log.warn("s3Path is null or empty, skipping processing");
                    return Mono.empty();
                }
                
                return Mono.just(s3Path);
            }
            
            log.warn("Invalid S3 message format - missing Records or s3Path, skipping processing");
            return Mono.empty();
            
        } catch (Exception e) {
            log.error("Error parsing S3 event from message {}: {}", message.messageId(), e.getMessage(), e);
            return Mono.empty();
        }
    }
    
    private Mono<PayoutValidateRequestDTO> downloadAndProcessCsv(String s3Path) {
        if (s3Path == null || s3Path.trim().isEmpty()) {
            log.warn("S3 path is null or empty, skipping CSV processing");
            return Mono.empty();
        }
        
        String[] parts = s3Path.split("/", 2);
        if (parts.length != 2) {
            log.warn("Invalid S3 path format: '{}'. Expected format: bucket/object-key, skipping processing", s3Path);
            return Mono.empty();
        }
        
        String bucketName = parts[0].trim();
        String objectKey = parts[1].trim();
        
        if (bucketName.isEmpty()) {
            log.warn("Bucket name is empty in S3 path: {}, skipping processing", s3Path);
            return Mono.empty();
        }
        
        if (objectKey.isEmpty()) {
            log.warn("Object key is empty in S3 path: {}, skipping processing", s3Path);
            return Mono.empty();
        }
        
        log.debug(LogMessages.S3_FILE_DOWNLOAD_SUCCESS.getTemplate(), bucketName, objectKey);
        
        return s3Adapter.downloadCsvFile(bucketName, objectKey)
            .doOnNext(content -> log.debug("Successfully downloaded CSV file, content length: {}", content.length()))
            .doOnError(error -> log.error(LogMessages.S3_FILE_DOWNLOAD_ERROR.getTemplate(), 
                bucketName, objectKey, error.getMessage()))
            .flatMap(csvContent -> {
                log.debug(LogMessages.CSV_PARSING_STARTED.getTemplate(), objectKey);
                return csvProcessingService.parseCsvToDto(csvContent);
            })
            .doOnError(error -> log.error(LogMessages.CSV_PARSING_ERROR.getTemplate(), objectKey, error.getMessage()));
    }
    
    private Mono<PayerUseCase.DisbursementResult> processPayer(PayoutValidateRequestDTO dto) {
        if (dto == null) {
            log.warn("DisbursementValidateRequestDTO is null, skipping processing");
            return Mono.empty();
        }
        
        log.debug("Processing disbursement with {} recipients", 
            dto.getRecipients() != null ? dto.getRecipients().size() : 0);
        
        return Mono.just(dto)
            .map(PayoutMapper::toDomain)
            .doOnNext(disbursement -> log.debug("Successfully mapped DTO to domain object"))
            .doOnError(error -> log.error("Failed to map DTO to domain: {}", error.getMessage()))
            .doOnNext(disbursement -> {
                // Generar transactionIds determinísticos para prevenir duplicados
                log.debug("Generating deterministic transaction IDs for {} recipients", 
                    disbursement.getRecipients() != null ? disbursement.getRecipients().size() : 0);
                PayoutIdGenerator.generateAndSetTransactionIds(disbursement);
            })
            .flatMap(disbursement -> {
                log.debug("Sending disbursement to use case");
                return PayerUseCase.sendDisbursement(disbursement);
            })
            .doOnNext(result -> log.info("Disbursement processed successfully with status: {}", result.getStatus()))
            .doOnError(error -> log.error("Failed to process disbursement: {}", error.getMessage()));
    }
}
