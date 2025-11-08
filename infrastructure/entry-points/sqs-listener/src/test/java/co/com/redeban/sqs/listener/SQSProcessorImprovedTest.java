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
import org.junit.jupiter.api.DisplayName;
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
@DisplayName("SQSProcessor Improved Edge Cases Tests")
class SQSProcessorImprovedTest {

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

    private PayoutValidateRequestDTO testDto;
    private Payout testPayout;
    private PayerUseCase.DisbursementResult testResult;

    @BeforeEach
    void setUp() {
        testDto = new PayoutValidateRequestDTO();
        testDto.setDigitalToken("TEST_TOKEN");

        testPayout = Payout.builder().build();
        testResult = new PayerUseCase.DisbursementResult("test-id", "SUCCESS", Collections.emptyList(), Collections.emptyList());
    }

    @Test
    @DisplayName("Should handle null message gracefully")
    void shouldHandleNullMessage() {
        // When & Then
        StepVerifier.create(sqsProcessor.apply(null))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle message with null body")
    void shouldHandleMessageWithNullBody() {
        // Given
        Message nullBodyMessage = Message.builder()
                .messageId("test-message-id")
                .body(null)
                .build();

        // When & Then
        StepVerifier.create(sqsProcessor.apply(nullBodyMessage))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle message with empty body")
    void shouldHandleMessageWithEmptyBody() {
        // Given
        Message emptyBodyMessage = Message.builder()
                .messageId("test-message-id")
                .body("")
                .build();

        // When & Then
        StepVerifier.create(sqsProcessor.apply(emptyBodyMessage))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle empty Records array")
    void shouldHandleEmptyRecordsArray() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":[]}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(0);

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle null Records array")
    void shouldHandleNullRecordsArray() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":null}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(null);

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle missing s3 property in record")
    void shouldHandleMissingS3PropertyInRecord() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":[{\"eventName\":\"ObjectCreated:Put\"}]}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(false);

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle missing bucket or object in S3 event")
    void shouldHandleMissingBucketOrObject() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":[{\"s3\":{}}]}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(null);
        when(s3Node.get("object")).thenReturn(null);

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle empty bucket name or object key")
    void shouldHandleEmptyBucketNameOrObjectKey() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"Records\":[{\"s3\":{\"bucket\":{\"name\":\"\"},\"object\":{\"key\":\"\"}}}]}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode recordsNode = mock(JsonNode.class);
        JsonNode recordNode = mock(JsonNode.class);
        JsonNode s3Node = mock(JsonNode.class);
        JsonNode bucketNode = mock(JsonNode.class);
        JsonNode bucketNameNode = mock(JsonNode.class);
        JsonNode objectNode = mock(JsonNode.class);
        JsonNode objectKeyNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(true);
        when(mockJsonNode.get("Records")).thenReturn(recordsNode);
        when(recordsNode.size()).thenReturn(1);
        when(recordsNode.get(0)).thenReturn(recordNode);
        when(recordNode.has("s3")).thenReturn(true);
        when(recordNode.get("s3")).thenReturn(s3Node);
        when(s3Node.get("bucket")).thenReturn(bucketNode);
        when(s3Node.get("object")).thenReturn(objectNode);
        when(bucketNode.get("name")).thenReturn(bucketNameNode);
        when(objectNode.get("key")).thenReturn(objectKeyNode);
        when(bucketNameNode.asText()).thenReturn("");
        when(objectKeyNode.asText()).thenReturn("");

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle null s3Path")
    void shouldHandleNullS3Path() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":null}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(null);

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle empty s3Path")
    void shouldHandleEmptyS3Path() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("");

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle S3 path with only bucket name")
    void shouldHandleS3PathWithOnlyBucketName() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"bucket-only\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("bucket-only");

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle S3 path with empty bucket")
    void shouldHandleS3PathWithEmptyBucket() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"/object-key\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("/object-key");

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle S3 path with empty object key")
    void shouldHandleS3PathWithEmptyObjectKey() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"bucket-name/\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("bucket-name/");

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter, never()).downloadCsvFile(anyString(), anyString());
        verify(csvProcessingService, never()).parseCsvToDto(anyString());
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should handle null DTO from CSV processing")
    void shouldHandleNullDtoFromCsvProcessing() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"test-bucket/test-key.csv\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("test-bucket/test-key.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "test-key.csv"))
                .thenReturn(Mono.just("csv-content"));
        when(csvProcessingService.parseCsvToDto("csv-content"))
                .thenReturn(Mono.empty()); // Return empty Mono for null DTO

        // When & Then
        StepVerifier.create(sqsProcessor.apply(message))
                .verifyComplete();

        verify(s3Adapter).downloadCsvFile("test-bucket", "test-key.csv");
        verify(csvProcessingService).parseCsvToDto("csv-content");
        verify(PayerUseCase, never()).sendDisbursement(any());
    }

    @Test
    @DisplayName("Should successfully process valid S3 path with detailed logging")
    void shouldSuccessfullyProcessValidS3PathWithDetailedLogging() throws Exception {
        // Given
        Message message = Message.builder()
                .messageId("test-message-id")
                .body("{\"s3Path\":\"test-bucket/folder/subfolder/test-file.csv\"}")
                .build();

        JsonNode mockJsonNode = mock(JsonNode.class);
        JsonNode s3PathNode = mock(JsonNode.class);

        when(objectMapper.readTree(message.body())).thenReturn(mockJsonNode);
        when(mockJsonNode.has("Records")).thenReturn(false);
        when(mockJsonNode.has("s3Path")).thenReturn(true);
        when(mockJsonNode.get("s3Path")).thenReturn(s3PathNode);
        when(s3PathNode.asText()).thenReturn("test-bucket/folder/subfolder/test-file.csv");

        when(s3Adapter.downloadCsvFile("test-bucket", "folder/subfolder/test-file.csv"))
                .thenReturn(Mono.just("csv-content-data"));
        when(csvProcessingService.parseCsvToDto("csv-content-data"))
                .thenReturn(Mono.just(testDto));

        try (MockedStatic<PayoutMapper> mapperMock = mockStatic(PayoutMapper.class)) {
            mapperMock.when(() -> PayoutMapper.toDomain(testDto)).thenReturn(testPayout);
            when(PayerUseCase.sendDisbursement(testPayout)).thenReturn(Mono.just(testResult));

            // When & Then
            StepVerifier.create(sqsProcessor.apply(message))
                    .verifyComplete();

            verify(s3Adapter).downloadCsvFile("test-bucket", "folder/subfolder/test-file.csv");
            verify(csvProcessingService).parseCsvToDto("csv-content-data");
            verify(PayerUseCase).sendDisbursement(testPayout);
            mapperMock.verify(() -> PayoutMapper.toDomain(testDto));
        }
    }
}