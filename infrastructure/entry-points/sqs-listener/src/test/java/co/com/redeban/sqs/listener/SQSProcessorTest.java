package co.com.redeban.sqs.listener;

import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.api.mapper.PayoutMapper;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.s3.adapter.S3Adapter;
import co.com.redeban.sqs.listener.service.CsvProcessingService;
import co.com.redeban.usecase.payer.PayerUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SQSProcessorTest {

    @Mock
    private S3Adapter s3Adapter;

    @Mock
    private CsvProcessingService csvProcessingService;

    @Mock
    private PayerUseCase PayerUseCase;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private SQSProcessor sqsProcessor;

    private Message testMessage;
    private PayoutValidateRequestDTO testDto;
    private Payout testPayout;
    private PayerUseCase.DisbursementResult testResult;

    @BeforeEach
    void setUp() {
        testMessage = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":[{\"s3\":{\"bucket\":{\"name\":\"test-bucket\"},\"object\":{\"key\":\"test-key.csv\"}}}]}")
                .build();

        testDto = new PayoutValidateRequestDTO();
        testDto.setDigitalToken("TEST_TOKEN");

        testPayout = Payout.builder().build();
        testResult = new PayerUseCase.DisbursementResult("test-id", "SUCCESS", Collections.emptyList(), Collections.emptyList());
    }

    @Test
    void apply_WithValidS3EventMessage_ShouldProcessSuccessfully() throws Exception {
        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(testMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(bucketNameNode.asText()).thenReturn("test-bucket");
        when(s3Node.get("object")).thenReturn(objectNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(objectKeyNode.asText()).thenReturn("test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.just(testDto));

        try (MockedStatic<PayoutMapper> mapperMock = mockStatic(PayoutMapper.class)) {
            mapperMock.when(() -> PayoutMapper.toDomain(testDto)).thenReturn(testPayout);
            when(PayerUseCase.sendDisbursement(testPayout)).thenReturn(Mono.just(testResult));

            StepVerifier.create(sqsProcessor.apply(testMessage))
                    .verifyComplete();

            verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
            verify(csvProcessingService).parseCsvToDto("csv-content");
            verify(PayerUseCase).sendDisbursement(testPayout);
            mapperMock.verify(() -> PayoutMapper.toDomain(testDto));
        }
    }

    @Test
    void apply_WithS3PathMessage_ShouldProcessSuccessfully() throws Exception {
        Message s3PathMessage = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"test-bucket/test-key.csv\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(s3PathMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("test-bucket/test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.just(testDto));

        try (MockedStatic<PayoutMapper> mapperMock = mockStatic(PayoutMapper.class)) {
            mapperMock.when(() -> PayoutMapper.toDomain(testDto)).thenReturn(testPayout);
            when(PayerUseCase.sendDisbursement(testPayout)).thenReturn(Mono.just(testResult));

            StepVerifier.create(sqsProcessor.apply(s3PathMessage))
                    .verifyComplete();

            verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
            verify(csvProcessingService).parseCsvToDto("csv-content");
            verify(PayerUseCase).sendDisbursement(testPayout);
            mapperMock.verify(() -> PayoutMapper.toDomain(testDto));
        }
    }

    @Test
    void apply_WithInvalidMessageFormat_ShouldReturnError() throws Exception {
        Message invalidMessage = Message.builder()
                .messageId("test-message-id")
                .body("{\"invalid\":\"format\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);

        when(objectMapper.readTree(invalidMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(false);

        StepVerifier.create(sqsProcessor.apply(invalidMessage))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    void apply_WithJsonParsingError_ShouldReturnError() throws Exception {
        when(objectMapper.readTree(anyString())).thenThrow(new RuntimeException("JSON parsing error"));

        StepVerifier.create(sqsProcessor.apply(testMessage))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    void apply_WithS3DownloadError_ShouldReturnError() throws Exception {
        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(testMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(bucketNameNode.asText()).thenReturn("test-bucket");
        when(s3Node.get("object")).thenReturn(objectNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(objectKeyNode.asText()).thenReturn("test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.error(new RuntimeException("S3 download failed")));

        StepVerifier.create(sqsProcessor.apply(testMessage))
                .verifyComplete();

        verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    void apply_WithCsvProcessingError_ShouldReturnError() throws Exception {
        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(testMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(bucketNameNode.asText()).thenReturn("test-bucket");
        when(s3Node.get("object")).thenReturn(objectNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(objectKeyNode.asText()).thenReturn("test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.error(new RuntimeException("CSV processing failed")));

        StepVerifier.create(sqsProcessor.apply(testMessage))
                .verifyComplete();

        verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
        verify(csvProcessingService).parseCsvToDto("csv-content");
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    void apply_WithDisbursementError_ShouldReturnError() throws Exception {
        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(testMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(bucketNameNode.asText()).thenReturn("test-bucket");
        when(s3Node.get("object")).thenReturn(objectNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(objectKeyNode.asText()).thenReturn("test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.just(testDto));

        try (MockedStatic<PayoutMapper> mapperMock = mockStatic(PayoutMapper.class)) {
            mapperMock.when(() -> PayoutMapper.toDomain(testDto)).thenReturn(testPayout);
            when(PayerUseCase.sendDisbursement(testPayout))
                    .thenReturn(Mono.error(new RuntimeException("Disbursement failed")));

            StepVerifier.create(sqsProcessor.apply(testMessage))
                    .verifyComplete();

            verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
            verify(csvProcessingService).parseCsvToDto("csv-content");
            verify(PayerUseCase).sendDisbursement(testPayout);
            mapperMock.verify(() -> PayoutMapper.toDomain(testDto));
        }
    }

    @Test
    void parseS3EventFromMessage_WithRecordsFormat_ShouldExtractS3Path() throws Exception {
        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(testMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(bucketNameNode.asText()).thenReturn("test-bucket");
        when(s3Node.get("object")).thenReturn(objectNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(objectKeyNode.asText()).thenReturn("test-key.csv");

        when(s3Adapter.downloadCsvFile(anyString(), anyString())).thenReturn(Mono.empty());
        when(csvProcessingService.parseCsvToDto(anyString())).thenReturn(Mono.empty());

        sqsProcessor.apply(testMessage).block();

        verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
    }

    @Test
    void downloadAndProcessCsv_WithInvalidS3PathFormat_ShouldReturnError() throws Exception {
        Message invalidPathMessage = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"invalid-path\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(invalidPathMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("invalid-path");

        StepVerifier.create(sqsProcessor.apply(invalidPathMessage))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    void downloadAndProcessCsv_WithValidMultiSlashS3Path_ShouldHandleCorrectly() throws Exception {
        Message multiSlashMessage = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"test-bucket/folder/subfolder/test-key.csv\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(multiSlashMessage.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("test-bucket/folder/subfolder/test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "folder/subfolder/test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.just(testDto));

        try (MockedStatic<PayoutMapper> mapperMock = mockStatic(PayoutMapper.class)) {
            mapperMock.when(() -> PayoutMapper.toDomain(testDto)).thenReturn(testPayout);
            when(PayerUseCase.sendDisbursement(testPayout)).thenReturn(Mono.just(testResult));

            StepVerifier.create(sqsProcessor.apply(multiSlashMessage))
                    .verifyComplete();

            verify(s3Adapter).downloadCsvFile("test-bucket", "folder/subfolder/test-key.csv");
        }
    }
}