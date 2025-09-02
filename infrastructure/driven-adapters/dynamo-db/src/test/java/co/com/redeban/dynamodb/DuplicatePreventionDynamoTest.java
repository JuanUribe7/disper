package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisbursementEntity;
import co.com.redeban.dynamodb.entity.TransactionEntity;
import co.com.redeban.model.disbursementmessage.Creditor;
import co.com.redeban.model.disbursementmessage.Debtor;
import co.com.redeban.model.disbursementmessage.PayoutMessage;
import co.com.redeban.model.payer.Account;
import co.com.redeban.model.payer.Contact;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payout.Payout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuplicatePreventionDynamoTest {

    @Mock
    private DynamoDbEnhancedAsyncClient enhancedAsyncClient;
    @Mock
    private DynamoDbAsyncTable<DisbursementEntity> disbursementTable;
    @Mock
    private DynamoDbAsyncTable<TransactionEntity> transactionTable;

    private PayoutDynamoDBAdapter payoutAdapter;
    private TransactionDynamoDBAdapter transactionAdapter;

    @BeforeEach
    void setUp() {
        // Setup disbursement table mock
        when(enhancedAsyncClient.table(eq("disbursements-table"), any(TableSchema.class)))
                .thenReturn(disbursementTable);
        
        // Setup transaction table mock
        when(enhancedAsyncClient.table(eq("transactions-table"), any(TableSchema.class)))
                .thenReturn(transactionTable);
        
        payoutAdapter = new PayoutDynamoDBAdapter(enhancedAsyncClient, "disbursements-table");
        transactionAdapter = new TransactionDynamoDBAdapter(enhancedAsyncClient, "transactions-table");
    }

    @Test
    void shouldUseSameDisbursementIdForIdenticalPayouts() {
        // Arrange
        Payout identicalPayout1 = createTestPayout();
        Payout identicalPayout2 = createTestPayout(); // Identical data
        Payer testPayer = createTestPayer();
        String deterministicId = "DISB-DETERMINISTIC-123";
        
        when(disbursementTable.putItem(any(DisbursementEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        
        // Act - Save the same payout twice with the same deterministic ID
        StepVerifier.create(payoutAdapter.save(identicalPayout1, testPayer, deterministicId))
                .verifyComplete();
                
        StepVerifier.create(payoutAdapter.save(identicalPayout2, testPayer, deterministicId))
                .verifyComplete();
        
        // Assert - Verify both calls used the same ID
        ArgumentCaptor<DisbursementEntity> entityCaptor = ArgumentCaptor.forClass(DisbursementEntity.class);
        verify(disbursementTable, times(2)).putItem(entityCaptor.capture());
        
        List<DisbursementEntity> capturedEntities = entityCaptor.getAllValues();
        assertEquals(2, capturedEntities.size());
        
        DisbursementEntity entity1 = capturedEntities.get(0);
        DisbursementEntity entity2 = capturedEntities.get(1);
        
        // Both entities should have the same requestId (which is the deterministic disbursement ID)
        assertEquals(entity1.getRequestId(), entity2.getRequestId(), 
                "Identical payouts should generate the same requestId");
        assertEquals(deterministicId, entity1.getRequestId(), 
                "RequestId should match the provided deterministic ID");
        
        // Other key fields should also be identical
        assertEquals(entity1.getNit(), entity2.getNit());
        assertEquals(entity1.getTotalAmount(), entity2.getTotalAmount());
        assertEquals(entity1.getOriginDateTime(), entity2.getOriginDateTime());
    }

    @Test
    void shouldGenerateCorrectCreatedAtForTransaction() {
        // Arrange
        PayoutMessage message = createTestDisbursementMessage();
        message.setCreatedAtDateTime("2025-08-20T23:11:35.652"); // Full timestamp
        
        when(transactionTable.putItem(any(TransactionEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        
        // Act
        StepVerifier.create(transactionAdapter.save(message))
                .verifyComplete();
        
        // Assert
        ArgumentCaptor<TransactionEntity> entityCaptor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(transactionTable).putItem(entityCaptor.capture());
        
        TransactionEntity capturedEntity = entityCaptor.getValue();
        
        // Verify the createdAt field is correctly extracted as date only
        assertEquals("2025-08-20", capturedEntity.getCreatedAt(), 
                "CreatedAt should be extracted as date only from createdAtDateTime");
        assertEquals("2025-08-20T23:11:35.652", capturedEntity.getCreatedAtDateTime(),
                "CreatedAtDateTime should remain as full timestamp");
    }

    @Test
    void shouldExtractNitFromDebtor() {
        // Arrange
        PayoutMessage message = createTestDisbursementMessage();
        message.getDebtor().setNit("987654321");
        
        when(transactionTable.putItem(any(TransactionEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        
        // Act
        StepVerifier.create(transactionAdapter.save(message))
                .verifyComplete();
        
        // Assert
        ArgumentCaptor<TransactionEntity> entityCaptor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(transactionTable).putItem(entityCaptor.capture());
        
        TransactionEntity capturedEntity = entityCaptor.getValue();
        
        // Verify NIT is correctly extracted from debtor
        assertEquals("987654321", capturedEntity.getNit(), 
                "NIT should be extracted from debtor");
    }

    @Test
    void shouldHandleCreatedAtDateTimeParsingErrors() {
        // Arrange
        PayoutMessage message = createTestDisbursementMessage();
        message.setCreatedAtDateTime("invalid-date-format"); // Invalid format
        
        when(transactionTable.putItem(any(TransactionEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        
        // Act
        StepVerifier.create(transactionAdapter.save(message))
                .verifyComplete();
        
        // Assert
        ArgumentCaptor<TransactionEntity> entityCaptor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(transactionTable).putItem(entityCaptor.capture());
        
        TransactionEntity capturedEntity = entityCaptor.getValue();
        
        // Verify fallback to current date when parsing fails
        assertNotNull(capturedEntity.getCreatedAt(), 
                "CreatedAt should fallback to current date when parsing fails");
        assertTrue(capturedEntity.getCreatedAt().matches("\\d{4}-\\d{2}-\\d{2}"), 
                "CreatedAt should be in YYYY-MM-DD format");
    }

    @Test
    void shouldCreateGSICompatibleCreatedAtField() {
        // Arrange
        PayoutMessage message1 = createTestDisbursementMessage();
        message1.setCreatedAtDateTime("2025-08-20T10:30:45.123");
        
        PayoutMessage message2 = createTestDisbursementMessage();
        message2.setCreatedAtDateTime("2025-08-20T15:45:30.789"); // Same date, different time
        
        PayoutMessage message3 = createTestDisbursementMessage();
        message3.setCreatedAtDateTime("2025-08-21T12:00:00.000"); // Different date
        
        when(transactionTable.putItem(any(TransactionEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        
        // Act
        StepVerifier.create(transactionAdapter.save(message1))
                .verifyComplete();
        StepVerifier.create(transactionAdapter.save(message2))
                .verifyComplete();
        StepVerifier.create(transactionAdapter.save(message3))
                .verifyComplete();
        
        // Assert
        ArgumentCaptor<TransactionEntity> entityCaptor = ArgumentCaptor.forClass(TransactionEntity.class);
        verify(transactionTable, times(3)).putItem(entityCaptor.capture());
        
        List<TransactionEntity> capturedEntities = entityCaptor.getAllValues();
        assertEquals(3, capturedEntities.size());
        
        // Verify same date transactions have the same createdAt value (for GSI grouping)
        assertEquals("2025-08-20", capturedEntities.get(0).getCreatedAt());
        assertEquals("2025-08-20", capturedEntities.get(1).getCreatedAt());
        assertEquals("2025-08-21", capturedEntities.get(2).getCreatedAt());
        
        // Verify first two can be queried together using GSI on the same date
        assertEquals(capturedEntities.get(0).getCreatedAt(), capturedEntities.get(1).getCreatedAt(),
                "Transactions on the same date should have the same createdAt value for GSI queries");
    }

    private Payout createTestPayout() {
        return Payout.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .originDateTime("2025-01-01T12:00:00")
                .dispersionDateTime("2025-01-01T12:05:00")
                .createdAtDateTime("2025-01-01T12:00:00.000")
                .dispersionReference("REF-123")
                .totalAmount(BigDecimal.valueOf(1000))
                .origin("TEST")
                .xForwardedFor("127.0.0.1")
                .recipients(Collections.emptyList())
                .build();
    }

    private Payer createTestPayer() {
        return Payer.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .name("Test Payer")
                .contact(Contact.builder()
                        .address("Test Address")
                        .postalCode("12345")
                        .daneCode("001")
                        .townName("Test Town")
                        .country("Colombia")
                        .mobileNumber("3001234567")
                        .email("test@example.com")
                        .build())
                .account(Account.builder()
                        .cu("CU-001")
                        .fiid("FI-001")
                        .typeAccount("SAVINGS")
                        .accountNumber("1234567890")
                        .ageAccount("12")
                        .build())
                .build();
    }

    private PayoutMessage createTestDisbursementMessage() {
        return PayoutMessage.builder()
                .requestId("REQ-123")
                .transactionId("TXN-456")
                .nit("123456789")
                .originDateTime("2025-01-01T12:00:00")
                .dispersionDateTime("2025-01-01T12:05:00")
                .createdAtDateTime("2025-01-01T12:00:00.000")
                .dispersionReference("REF-123")
                .debtor(Debtor.builder()
                        .nit("123456789")
                        .name("Test Debtor")
                        .build())
                .creditor(Creditor.builder()
                        .serial("SERIAL-001")
                        .key("@recipient.key")
                        .currency("COP")
                        .amount(BigDecimal.valueOf(500))
                        .build())
                .build();
    }
}