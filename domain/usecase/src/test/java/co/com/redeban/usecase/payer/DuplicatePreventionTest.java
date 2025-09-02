package co.com.redeban.usecase.payer;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursementmessage.gateways.PayoutMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.model.payer.Account;
import co.com.redeban.model.payer.Contact;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payer.gateways.PayerRepository;
import co.com.redeban.model.payout.gateways.PayoutRepository;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.model.transaction.gateways.TransactionRepository;
import co.com.redeban.usecase.payer.util.PayoutIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuplicatePreventionTest {

    @Mock
    private PayerRepository payerRepository;
    @Mock
    private PayoutRepository payoutRepository;
    @Mock
    private PayoutMessageSender payoutMessageSender;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CacheGateway cacheGateway;
    @Mock
    private Logger logger;

    private PayerUseCase payerUseCase;

    @BeforeEach
    void setUp() {
        payerUseCase = new PayerUseCase(
            payerRepository,
            payoutRepository,
                payoutMessageSender,
            transactionRepository,
            cacheGateway,
            logger
        );
    }

    @Test
    void shouldGenerateConsistentDeterministicDisbursementId() {
        // Arrange
        Payout payout1 = createTestPayout();
        Payout payout2 = createTestPayout(); // Identical payout
        
        // Act - Use the utility class directly
        String id1 = PayoutIdGenerator.generateDeterministicDisbursementId(payout1);
        String id2 = PayoutIdGenerator.generateDeterministicDisbursementId(payout2);
        
        // Assert
        assertNotNull(id1);
        assertNotNull(id2);
        assertEquals(id1, id2, "Same payout data should generate identical disbursement IDs");
        assertTrue(id1.startsWith("DISB-"), "ID should have DISB- prefix");
    }

    @Test
    void shouldGenerateConsistentDeterministicTransactionId() {
        // Arrange
        Payout payout1 = createTestPayout();
        Payout payout2 = createTestPayout(); // Identical payout
        DisbursementRecipient recipient1 = createTestRecipient();
        DisbursementRecipient recipient2 = createTestRecipient(); // Identical recipient
        
        // Act - Use the utility class directly
        String txnId1 = PayoutIdGenerator.generateDeterministicTransactionId(payout1, recipient1);
        String txnId2 = PayoutIdGenerator.generateDeterministicTransactionId(payout2, recipient2);
        
        // Assert
        assertNotNull(txnId1);
        assertNotNull(txnId2);
        assertEquals(txnId1, txnId2, "Same payout + recipient data should generate identical transaction IDs");
        assertTrue(txnId1.startsWith("TXN-"), "ID should have TXN- prefix");
    }

    @Test
    void shouldGenerateDifferentIdsForDifferentData() {
        // Arrange
        Payout payout1 = createTestPayout();
        Payout payout2 = createTestPayoutWithDifferentAmount();
        
        // Act - Use the utility class directly
        String id1 = PayoutIdGenerator.generateDeterministicDisbursementId(payout1);
        String id2 = PayoutIdGenerator.generateDeterministicDisbursementId(payout2);
        
        // Assert
        assertNotEquals(id1, id2, "Different payout data should generate different disbursement IDs");
    }

    @Test
    void shouldPreventDuplicateProcessingForSameCSVData() {
        // Arrange
        Payout identicalPayout1 = createTestPayout();
        Payout identicalPayout2 = createTestPayout(); // Same data as would come from processing same CSV twice
        Payer mockPayer = createTestPayer();
        
        // Mock the payer lookup
        when(cacheGateway.get(anyString())).thenReturn(null);
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(mockPayer));
        doNothing().when(cacheGateway).put(anyString(), any());
        
        // Mock repository saves
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("MSG-123"));
        
        // Act - Process the same payout twice (simulating CSV reprocessing)
        PayerUseCase.DisbursementResult result1 = payerUseCase.sendDisbursement(identicalPayout1).block();
        PayerUseCase.DisbursementResult result2 = payerUseCase.sendDisbursement(identicalPayout2).block();
        
        // Assert - Both should succeed
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals("SUCCESS", result1.getStatus());
        assertEquals("SUCCESS", result2.getStatus());
        
        // Assert - Verify that the same disbursementId was used both times
        ArgumentCaptor<String> disbursementIdCaptor = ArgumentCaptor.forClass(String.class);
        verify(payoutRepository, times(2)).save(any(), any(), disbursementIdCaptor.capture());
        
        List<String> capturedIds = disbursementIdCaptor.getAllValues();
        assertEquals(2, capturedIds.size());
        assertEquals(capturedIds.get(0), capturedIds.get(1), 
                "Both CSV processing attempts should use the same deterministic disbursement ID");
    }

    @Test
    void shouldPreventDuplicateProcessingForSameRESTAPIData() {
        // Arrange
        Payout restApiPayout1 = createTestPayoutFromRestApi();
        Payout restApiPayout2 = createTestPayoutFromRestApi(); // Same data as would come from REST API retry
        Payer mockPayer = createTestPayerForRestApi();
        
        // Mock the payer lookup
        when(cacheGateway.get(anyString())).thenReturn(null);
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(mockPayer));
        doNothing().when(cacheGateway).put(anyString(), any());
        
        // Mock repository saves
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("MSG-456"));
        
        // Act - Process the same REST API request twice (simulating API retry)
        PayerUseCase.DisbursementResult result1 = payerUseCase.sendDisbursement(restApiPayout1).block();
        PayerUseCase.DisbursementResult result2 = payerUseCase.sendDisbursement(restApiPayout2).block();
        
        // Assert - Both should succeed
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals("SUCCESS", result1.getStatus());
        assertEquals("SUCCESS", result2.getStatus());
        
        // Assert - Verify that the same disbursementId was used both times
        ArgumentCaptor<String> disbursementIdCaptor = ArgumentCaptor.forClass(String.class);
        verify(payoutRepository, times(2)).save(any(), any(), disbursementIdCaptor.capture());
        
        List<String> capturedIds = disbursementIdCaptor.getAllValues();
        assertEquals(2, capturedIds.size());
        assertEquals(capturedIds.get(0), capturedIds.get(1), 
                "Both REST API processing attempts should use the same deterministic disbursement ID");
    }

    @Test
    void shouldGenerateConsistentIdsIgnoringVariableFields() {
        // Arrange - Test that variable fields (timestamps, references) don't affect ID generation
        Payout payout1 = Payout.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .originDateTime("2025-01-01T12:00:00")
                .dispersionDateTime("2025-01-01T12:05:00") // Different dispersion time
                .dispersionReference("REF-123") // Different reference
                .totalAmount(BigDecimal.valueOf(500)) // Match recipient amount
                .cu("CU-001")
                .recipients(Arrays.asList(createTestRecipient()))
                .build();
                
        Payout payout2 = Payout.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")  
                .originDateTime("2025-01-01T10:00:00") // Different origin time
                .dispersionDateTime("2025-01-01T15:30:00") // Different dispersion time
                .dispersionReference("REF-999") // Different reference
                .totalAmount(BigDecimal.valueOf(500)) // Match recipient amount
                .cu("CU-001")
                .recipients(Arrays.asList(createTestRecipient()))
                .build();
        
        // Act - Same core content should generate same ID despite different timestamps
        String id1 = PayoutIdGenerator.generateDeterministicDisbursementId(payout1);
        String id2 = PayoutIdGenerator.generateDeterministicDisbursementId(payout2);
        
        // Assert - IDs should be the same because we ignore variable fields
        assertEquals(id1, id2, 
                "Same core content should generate identical IDs regardless of timestamps and references");
    }

    private Payout createTestPayout() {
        return Payout.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .originDateTime("2025-01-01T12:00:00")
                .dispersionReference("REF-123")
                .totalAmount(BigDecimal.valueOf(500)) // Match recipient amount
                .cu("CU-001")
                .recipients(Arrays.asList(createTestRecipient()))
                .build();
    }

    private Payout createTestPayoutWithDifferentAmount() {
        return Payout.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .originDateTime("2025-01-01T12:00:00")
                .dispersionReference("REF-123")
                .totalAmount(BigDecimal.valueOf(2000)) // Different amount
                .cu("CU-001")
                .recipients(Arrays.asList(createTestRecipient()))
                .build();
    }

    private Payout createTestPayoutFromRestApi() {
        return Payout.builder()
                .nit("987654321")
                .digitalToken("REST_TOKEN456")
                .originDateTime("2025-01-01T14:30:00")
                .dispersionReference("REST-REF-456")
                .totalAmount(BigDecimal.valueOf(500)) // Match recipient amount
                .cu("CU-001") // Match Payer account CU
                .recipients(Arrays.asList(createTestRecipient()))
                .build();
    }

    private DisbursementRecipient createTestRecipient() {
        DisbursementRecipient recipient = new DisbursementRecipient();
        recipient.setSerial("SERIAL-001");
        recipient.setKey("@recipient.key");
        recipient.setAmount(BigDecimal.valueOf(500));
        recipient.setCurrency("COP");
        recipient.setTaxRate(BigDecimal.valueOf(19));
        recipient.setTip(BigDecimal.ZERO);
        return recipient;
    }

    private Payer createTestPayer() {
        return Payer.builder()
                .nit("123456789")
                .digitalToken("TOKEN123")
                .name("Test Payer")
                .isActive(true) // Required for validation
                .contact(Contact.builder()
                        .address("Test Address")
                        .postalCode("12345") // Required for Contact validation
                        .daneCode("05001") // Required for Contact validation
                        .townName("Test Town") // Required for Contact validation
                        .country("Colombia") // Required for Contact validation
                        .mobileNumber("1234567890") // Required for Contact validation
                        .email("test@example.com") // Required for Contact validation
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

    private Payer createTestPayerForRestApi() {
        return Payer.builder()
                .nit("987654321")
                .digitalToken("REST_TOKEN456")
                .name("Test REST API Payer")
                .isActive(true) // Required for validation
                .contact(Contact.builder()
                        .address("REST API Address")
                        .postalCode("54321") // Required for Contact validation
                        .daneCode("05001") // Required for Contact validation
                        .townName("REST Town") // Required for Contact validation
                        .country("Colombia") // Required for Contact validation
                        .mobileNumber("0987654321") // Required for Contact validation
                        .email("rest@example.com") // Required for Contact validation
                        .build())
                .account(Account.builder()
                        .cu("CU-001") // Same CU as payout
                        .fiid("FI-002")
                        .typeAccount("CURRENT")
                        .accountNumber("0987654321")
                        .ageAccount("24")
                        .build())
                .build();
    }
}