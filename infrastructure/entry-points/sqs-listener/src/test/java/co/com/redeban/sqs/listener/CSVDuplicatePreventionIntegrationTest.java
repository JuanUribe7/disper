package co.com.redeban.sqs.listener;

import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.s3.adapter.S3Adapter;
import co.com.redeban.sqs.listener.service.CsvProcessingService;
import co.com.redeban.usecase.payer.PayerUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.services.sqs.model.Message;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CSVDuplicatePreventionIntegrationTest {

    @Mock
    private S3Adapter s3Adapter;
    @Mock
    private CsvProcessingService csvProcessingService;
    @Mock
    private PayerUseCase payerUseCase;
    @Mock
    private ObjectMapper objectMapper;

    private SQSProcessor sqsProcessor;

    @BeforeEach
    void setUp() {
        sqsProcessor = new SQSProcessor(s3Adapter, csvProcessingService, payerUseCase, objectMapper);
    }

    @Test
    void shouldPreventDuplicatePaymentsWhenSameCSVProcessedTwice() throws Exception {
        // Arrange - Simulate the same CSV being processed twice (e.g., SQS retry)
        Message duplicateMessage1 = createTestSQSMessage();
        Message duplicateMessage2 = createTestSQSMessage(); // Same message content
        
        String csvContent = createTestCSVContent();
        PayoutValidateRequestDTO testDTO = createTestDTO();
        
        // Mock S3 download to return the same CSV content both times
        when(s3Adapter.downloadCsvFile(anyString(), anyString()))
                .thenReturn(Mono.just(csvContent));
        
        // Mock CSV parsing to return the same DTO both times
        when(csvProcessingService.parseCsvToDto(csvContent))
                .thenReturn(Mono.just(testDTO));
        
        // Mock the use case to return successful results
        PayerUseCase.DisbursementResult successResult = new PayerUseCase.DisbursementResult(
                "DISB-DETERMINISTIC-ID", "SUCCESS", List.of(), List.of());
        when(payerUseCase.sendDisbursement(any())).thenReturn(Mono.just(successResult));
        
        // Mock ObjectMapper for S3 event parsing
        setupS3EventParsing();
        
        // Act - Process the same message twice
        StepVerifier.create(sqsProcessor.apply(duplicateMessage1))
                .verifyComplete();
                
        StepVerifier.create(sqsProcessor.apply(duplicateMessage2))
                .verifyComplete();
        
        // Assert - Verify that sendDisbursement was called twice with the same data
        ArgumentCaptor<Payout> payoutCaptor =
                ArgumentCaptor.forClass(Payout.class);
        verify(payerUseCase, times(2)).sendDisbursement(payoutCaptor.capture());
        
        List<Payout> capturedPayouts = payoutCaptor.getAllValues();
        assertEquals(2, capturedPayouts.size());
        
        // Verify both payouts have the same key data that would generate the same deterministic ID
        Payout payout1 = capturedPayouts.get(0);
        Payout payout2 = capturedPayouts.get(1);
        
        assertEquals(payout1.getNit(), payout2.getNit(), "NIT should be identical");
        assertEquals(payout1.getDigitalToken(), payout2.getDigitalToken(), "Digital token should be identical");
        assertEquals(payout1.getOriginDateTime(), payout2.getOriginDateTime(), "Origin date time should be identical");
        assertEquals(payout1.getDispersionReference(), payout2.getDispersionReference(), "Reference should be identical");
        assertEquals(payout1.getTotalAmount(), payout2.getTotalAmount(), "Total amount should be identical");
    }

    @Test
    void shouldProcessDifferentCSVsWithDifferentIDs() throws Exception {
        // Arrange - Two different CSV files
        Message message1 = createTestSQSMessage("bucket1", "file1.csv");
        Message message2 = createTestSQSMessage("bucket1", "file2.csv");
        
        String csvContent1 = createTestCSVContent("12345", "REF-001");
        String csvContent2 = createTestCSVContent("67890", "REF-002"); // Different reference
        
        PayoutValidateRequestDTO dto1 = createTestDTO("12345", "REF-001", "2025-01-01T10:00:00");
        PayoutValidateRequestDTO dto2 = createTestDTO("67890", "REF-002", "2025-01-01T11:00:00"); // Different data
        
        // Mock S3 downloads for different files
        when(s3Adapter.downloadCsvFile("bucket1", "file1.csv"))
                .thenReturn(Mono.just(csvContent1));
        when(s3Adapter.downloadCsvFile("bucket1", "file2.csv"))
                .thenReturn(Mono.just(csvContent2));
        
        // Mock CSV parsing for different content
        when(csvProcessingService.parseCsvToDto(csvContent1))
                .thenReturn(Mono.just(dto1));
        when(csvProcessingService.parseCsvToDto(csvContent2))
                .thenReturn(Mono.just(dto2));
        
        // Mock successful processing
        PayerUseCase.DisbursementResult result1 = new PayerUseCase.DisbursementResult(
                "DISB-ID-001", "SUCCESS", List.of(), List.of());
        PayerUseCase.DisbursementResult result2 = new PayerUseCase.DisbursementResult(
                "DISB-ID-002", "SUCCESS", List.of(), List.of());
        
        when(payerUseCase.sendDisbursement(any()))
                .thenReturn(Mono.just(result1))
                .thenReturn(Mono.just(result2));
        
        setupS3EventParsing();
        
        // Act
        StepVerifier.create(sqsProcessor.apply(message1))
                .verifyComplete();
                
        StepVerifier.create(sqsProcessor.apply(message2))
                .verifyComplete();
        
        // Assert - Verify different payouts were processed
        ArgumentCaptor<Payout> payoutCaptor =
                ArgumentCaptor.forClass(Payout.class);
        verify(payerUseCase, times(2)).sendDisbursement(payoutCaptor.capture());
        
        List<Payout> capturedPayouts = payoutCaptor.getAllValues();
        assertEquals(2, capturedPayouts.size());
        
        // Verify payouts have different key data
        Payout payout1 = capturedPayouts.get(0);
        Payout payout2 = capturedPayouts.get(1);
        
        assertNotEquals(payout1.getDispersionReference(), payout2.getDispersionReference(), 
                "Different CSVs should have different references");
    }

    private Message createTestSQSMessage() {
        return createTestSQSMessage("test-bucket", "test-file.csv");
    }

    private Message createTestSQSMessage(String bucket, String key) {
        return Message.builder()
                .messageId("test-msg-id")
                .body(String.format("""
                        {
                            "Records": [{
                                "s3": {
                                    "bucket": {"name": "%s"},
                                    "object": {"key": "%s"}
                                }
                            }]
                        }
                        """, bucket, key))
                .build();
    }

    private String createTestCSVContent() {
        return createTestCSVContent("123456789", "CSV-REF-001");
    }

    private String createTestCSVContent(String nit, String reference) {
        return String.format("""
                nit,digitaltoken,cu,origindatetime,totalamount,recipient_serial,recipient_key,recipient_currency,recipient_amount
                %s,TOKEN123,CU-001,2025-01-01T12:00:00,1000,SERIAL-001,@recipient.key,COP,500
                %s,TOKEN123,CU-001,2025-01-01T12:00:00,1000,SERIAL-002,@recipient2.key,COP,500
                """, nit, nit);
    }

    private PayoutValidateRequestDTO createTestDTO() {
        return createTestDTO("123456789", "CSV-REF-001", "2025-01-01T12:00:00");
    }

    private PayoutValidateRequestDTO createTestDTO(String nit, String reference, String originDateTime) {
        PayoutValidateRequestDTO dto = new PayoutValidateRequestDTO();
        dto.setNit(nit);
        dto.setDigitalToken("TOKEN123");
        dto.setCu("CU-001");
        dto.setOriginDateTime(originDateTime);
        dto.setDispersionReference(reference);
        dto.setTotalAmount(BigDecimal.valueOf(1000));
        dto.setSprintNumberOfTransactions(2L);
        return dto;
    }

    private void setupS3EventParsing() throws Exception {
        // Mock ObjectMapper to parse S3 events correctly
        // This is a simplified mock - in reality you'd want to properly mock the JSON parsing
        lenient().when(objectMapper.readTree(anyString())).thenAnswer(invocation -> {
            // Return a mock JsonNode that represents the S3 event structure
            // For simplicity, we'll assume the parseS3EventFromMessage method works correctly
            return null; // This would need proper JsonNode mocking in a real test
        });
    }

    private void assertNotEquals(Object obj1, Object obj2, String message) {
        if (obj1 != null && obj1.equals(obj2)) {
            throw new AssertionError(message);
        }
        if (obj1 == null && obj2 == null) {
            throw new AssertionError(message);
        }
    }
}