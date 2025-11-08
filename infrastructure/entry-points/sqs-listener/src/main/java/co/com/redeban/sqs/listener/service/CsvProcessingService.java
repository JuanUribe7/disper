package co.com.redeban.sqs.listener.service;

import co.com.redeban.api.dto.PayoutRecipientRequestDTO;
import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.sqs.listener.constants.CsvProcessingConstants;
import co.com.redeban.sqs.listener.model.ProcessingResult;
import co.com.redeban.usecase.payer.log.LogMessages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

@Service
@Slf4j
public class CsvProcessingService {

    public Mono<PayoutValidateRequestDTO> parseCsvToDto(String csvContent) {
        return Mono.fromCallable(() -> {
            long startTime = System.currentTimeMillis();
            
            // Input validation
            validateCsvInput(csvContent);
            
            String[] lines = csvContent.split(CsvProcessingConstants.LINE_SEPARATOR_PATTERN);
            validateCsvStructure(lines);
            
            String[] headers = parseAndValidateHeaders(lines[0]);
            log.info(LogMessages.CSV_PARSING_STARTED.getTemplate(), lines.length);
            log.debug("CSV headers: {}", Arrays.toString(headers));
            
            // Parse all recipients with individual error handling
            List<ProcessingResult> results = parseRecipientsWithResults(lines, headers);
            
            // Log processing summary
            logProcessingSummary(results);
            
            // Extract valid recipients
            List<PayoutRecipientRequestDTO> validRecipients = results.stream()
                    .filter(ProcessingResult::isValid)
                    .map(ProcessingResult::getRecipient)
                    .toList();
            
            // Create main DTO
            PayoutValidateRequestDTO dto = buildMainDto(headers, lines[1], validRecipients);
            
            long endTime = System.currentTimeMillis();
            log.info(LogMessages.CSV_PARSING_SUCCESS.getTemplate(), validRecipients.size());
            
            return dto;
        });
    }

    private void validateCsvInput(String csvContent) {
        if (csvContent == null || csvContent.trim().isEmpty()) {
            throw new IllegalArgumentException(CsvProcessingConstants.ERROR_NULL_OR_EMPTY_CONTENT);
        }
    }
    
    private void validateCsvStructure(String[] lines) {
        if (lines.length < CsvProcessingConstants.MIN_REQUIRED_LINES) {
            throw new IllegalArgumentException(CsvProcessingConstants.ERROR_INSUFFICIENT_LINES);
        }
        
        if (lines.length - 1 > CsvProcessingConstants.MAX_RECIPIENTS_PER_FILE) {
            throw new IllegalArgumentException(
                String.format(CsvProcessingConstants.ERROR_TOO_MANY_RECIPIENTS, 
                CsvProcessingConstants.MAX_RECIPIENTS_PER_FILE)
            );
        }
    }
    
    private String[] parseAndValidateHeaders(String headerLine) {
        if (headerLine == null || headerLine.trim().isEmpty()) {
            throw new IllegalArgumentException(CsvProcessingConstants.ERROR_EMPTY_HEADER);
        }
        
        return headerLine.split(CsvProcessingConstants.CSV_DELIMITER);
    }
    
    private List<ProcessingResult> parseRecipientsWithResults(String[] lines, String[] headers) {
        List<ProcessingResult> results = new ArrayList<>();
        
        // Process each data line (skip header)
        IntStream.range(1, lines.length)
            .forEach(lineIndex -> {
                String line = lines[lineIndex];
                int lineNumber = lineIndex + 1; // 1-based line numbering
                
                if (line.trim().isEmpty()) {
                    log.debug("Skipping empty line {}", lineNumber);
                    return;
                }
                
                try {
                    ProcessingResult result = parseRecipientWithResult(line, headers, lineNumber);
                    results.add(result);
                } catch (Exception e) {
                    log.error(LogMessages.CSV_RECORD_VALIDATION_ERROR.getTemplate(), lineNumber, e.getMessage(), e);
                    results.add(ProcessingResult.failure(lineNumber, line, 
                        "Unexpected error: " + e.getMessage()));
                }
            });
        
        return results;
    }
    
    private ProcessingResult parseRecipientWithResult(String line, String[] headers, int lineNumber) {
        String[] values = line.split(CsvProcessingConstants.CSV_DELIMITER);
        ProcessingResult.ProcessingResultBuilder resultBuilder = ProcessingResult.builder()
                .lineNumber(lineNumber)
                .originalLine(line);
        
        PayoutRecipientRequestDTO recipient = new PayoutRecipientRequestDTO();
        List<String> warnings = new ArrayList<>();
        
        // Process each field
        for (int i = 0; i < Math.min(headers.length, values.length); i++) {
            String header = headers[i].trim().toLowerCase();
            String value = values[i].trim();
            
            processRecipientField(recipient, header, value, lineNumber, warnings);
        }
        
        // Apply defaults for missing required fields
        applyDefaults(recipient, lineNumber, warnings);
        
        ProcessingResult result = resultBuilder
                .recipient(recipient)
                .valid(true)
                .warnings(warnings)
                .build();
        
        return result;
    }
    
    private void processRecipientField(PayoutRecipientRequestDTO recipient, String header,
                                       String value, int lineNumber, List<String> warnings) {
        
        // Handle serial field
        if (Arrays.asList(CsvProcessingConstants.Headers.SERIAL_HEADERS).contains(header)) {
            recipient.setSerial(value);
            return;
        }
        
        // Handle key field
        if (Arrays.asList(CsvProcessingConstants.Headers.KEY_HEADERS).contains(header)) {
            recipient.setKey(value);
            return;
        }
        
        // Handle currency field
        if (Arrays.asList(CsvProcessingConstants.Headers.CURRENCY_HEADERS).contains(header)) {
            recipient.setCurrency(value);
            return;
        }
        
        // Handle amount field
        if (Arrays.asList(CsvProcessingConstants.Headers.AMOUNT_HEADERS).contains(header)) {
            recipient.setAmount(parseDecimalField(value, "amount", lineNumber, warnings));
            return;
        }
        
        // Handle tax rate field
        if (Arrays.asList(CsvProcessingConstants.Headers.TAX_RATE_HEADERS).contains(header)) {
            recipient.setTaxRate(parseDecimalField(value, "taxRate", lineNumber, warnings));
            return;
        }
        
        // Handle tip field
        if (Arrays.asList(CsvProcessingConstants.Headers.TIP_HEADERS).contains(header)) {
            recipient.setTip(parseDecimalField(value, "tip", lineNumber, warnings));
            return;
        }
        
        // Unknown header - just debug log
        log.debug("Unrecognized header '{}' in line {}", header, lineNumber);
    }
    
    private BigDecimal parseDecimalField(String value, String fieldName, int lineNumber, List<String> warnings) {
        if (value == null || value.isEmpty()) {
            return CsvProcessingConstants.DEFAULT_AMOUNT;
        }
        
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            String warning = String.format(CsvProcessingConstants.ERROR_INVALID_NUMBER_FORMAT, 
                    lineNumber, fieldName, value);
            warnings.add(warning);
            log.warn(warning);
            return CsvProcessingConstants.DEFAULT_AMOUNT;
        }
    }
    
    private void applyDefaults(PayoutRecipientRequestDTO recipient, int lineNumber, List<String> warnings) {
        if (recipient.getSerial() == null || recipient.getSerial().isEmpty()) {
            recipient.setSerial(CsvProcessingConstants.SERIAL_PREFIX + System.nanoTime());
            warnings.add("Generated default serial for line " + lineNumber);
        }
        
        if (recipient.getKey() == null || recipient.getKey().isEmpty()) {
            recipient.setKey(CsvProcessingConstants.KEY_PREFIX + System.nanoTime());
            warnings.add("Generated default key for line " + lineNumber);
        }
        
        if (recipient.getCurrency() == null || recipient.getCurrency().isEmpty()) {
            recipient.setCurrency(CsvProcessingConstants.DEFAULT_CURRENCY);
            warnings.add("Applied default currency (" + CsvProcessingConstants.DEFAULT_CURRENCY + ") for line " + lineNumber);
        }
        
        if (recipient.getAmount() == null) {
            recipient.setAmount(CsvProcessingConstants.DEFAULT_AMOUNT);
            warnings.add("Applied default amount (0) for line " + lineNumber);
        }
        
        if (recipient.getTaxRate() == null) {
            recipient.setTaxRate(CsvProcessingConstants.DEFAULT_TAX_RATE);
        }
        
        if (recipient.getTip() == null) {
            recipient.setTip(CsvProcessingConstants.DEFAULT_TIP);
        }
    }
    
    private void logProcessingSummary(List<ProcessingResult> results) {
        long validCount = results.stream().filter(ProcessingResult::isValid).count();
        long invalidCount = results.size() - validCount;
        long warningCount = results.stream().filter(ProcessingResult::hasWarnings).count();
        
        log.info("Processing summary - Total: {}, Valid: {}, Invalid: {}, With warnings: {}", 
                results.size(), validCount, invalidCount, warningCount);
        
        // Log failed records
        results.stream()
            .filter(r -> !r.isValid())
            .forEach(r -> log.error(LogMessages.CSV_RECORD_VALIDATION_ERROR.getTemplate(), 
                r.getLineNumber(), r.getErrorSummary()));
        
        // Log warnings
        results.stream()
            .filter(ProcessingResult::hasWarnings)
            .forEach(r -> log.warn(LogMessages.CSV_RECORD_VALIDATION_ERROR.getTemplate(), 
                r.getLineNumber(), r.getWarningSummary()));
    }
    
    private PayoutValidateRequestDTO buildMainDto(String[] headers, String firstDataLine,
                                                  List<PayoutRecipientRequestDTO> recipients) {
        PayoutValidateRequestDTO dto = new PayoutValidateRequestDTO();
        
        // Extract metadata from first data row
        String[] firstDataRow = firstDataLine.split(CsvProcessingConstants.CSV_DELIMITER);
        
        String digitalToken = extractValueByHeader(headers, firstDataRow, CsvProcessingConstants.Headers.DIGITAL_TOKEN);
        String nit = extractValueByHeader(headers, firstDataRow, CsvProcessingConstants.Headers.NIT);
        String cu = extractValueByHeader(headers, firstDataRow, CsvProcessingConstants.Headers.CU);
        String originDateTime = extractValueByHeader(headers, firstDataRow, CsvProcessingConstants.Headers.ORIGIN_DATE_TIME);
        
        // Set values with fallbacks
        dto.setDigitalToken(digitalToken != null ? digitalToken : CsvProcessingConstants.DEFAULT_DIGITAL_TOKEN);
        dto.setNit(nit != null ? nit : CsvProcessingConstants.DEFAULT_NIT);
        dto.setCu(cu != null ? cu : CsvProcessingConstants.DEFAULT_CU);
        dto.setOriginDateTime(originDateTime != null ? originDateTime : 
            LocalDateTime.now().format(CsvProcessingConstants.DATE_FORMATTER));
        dto.setDispersionDateTime(LocalDateTime.now().format(CsvProcessingConstants.DATE_FORMATTER));
        dto.setDispersionReference(CsvProcessingConstants.REFERENCE_PREFIX + System.currentTimeMillis());
        
        // Set recipients and calculate totals
        dto.setRecipients(recipients);
        dto.setSprintNumberOfTransactions((long) recipients.size());
        
        BigDecimal totalAmount = recipients.stream()
                .map(PayoutRecipientRequestDTO::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalAmount(totalAmount);
        
        return dto;
    }
    
    private String extractValueByHeader(String[] headers, String[] values, String targetHeader) {
        for (int i = 0; i < Math.min(headers.length, values.length); i++) {
            if (headers[i].trim().toLowerCase().equals(targetHeader.toLowerCase())) {
                String value = values[i].trim();
                return value.isEmpty() ? null : value;
            }
        }
        return null;
    }
}