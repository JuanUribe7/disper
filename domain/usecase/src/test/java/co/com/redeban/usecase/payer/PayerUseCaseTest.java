package co.com.redeban.usecase.payer;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.model.payout.gateways.PayoutRepository;
import co.com.redeban.model.disbursementmessage.gateways.PayoutMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.payer.Account;
import co.com.redeban.model.payer.Contact;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.model.transaction.gateways.TransactionRepository;
import co.com.redeban.usecase.payer.exception.PayerInvalidException;
import co.com.redeban.usecase.payer.exception.PayerNotFoundException;
import co.com.redeban.usecase.payer.exception.FatalException;
import co.com.redeban.usecase.payer.exception.PayoutInvalidException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PayerUseCaseTest {

    @Mock
    private co.com.redeban.model.payer.gateways.PayerRepository payerRepository;
    @Mock
    private PayoutRepository payoutRepository;
    @Mock
    private PayoutMessageSender payoutMessageSender;
    @Mock
    private CacheGateway cacheGateway;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private Logger logger;

    private PayerUseCase payerUseCase;

    @BeforeEach
    void setUp() {
        payerUseCase = new PayerUseCase(payerRepository, payoutRepository, payoutMessageSender,transactionRepository, cacheGateway, logger);
    }

    @Test
    void shouldProcessDisbursementSuccessfully() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS") && result.getSuccessfulRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldReturnPayerNotFound() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(PayerNotFoundException.class)
                .verify();
    }

    @Test
    void shouldReturnPayerInvalid() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(false); // Invalid Payer

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(PayerInvalidException.class)
                .verify();
    }

    @Test
    void shouldReturnPartialSuccessWhenOneRecipientFails() {
        DisbursementRecipient recipient1 = getRecipient("1", "key1", BigDecimal.valueOf(50));
        DisbursementRecipient recipient2 = getRecipient("2", "", BigDecimal.valueOf(50)); // Invalid key
        Payout payout = getDisbursement(BigDecimal.valueOf(100), recipient1, recipient2);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("PARTIAL_SUCCESS") && result.getSuccessfulRecipients().size() == 1 && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldReturnFailedWhenAllRecipientsFail() {
        DisbursementRecipient recipient = getRecipient("", "", BigDecimal.valueOf(100)); // Invalid serial and key but valid amount
        Payout payout = getDisbursement(BigDecimal.valueOf(100), recipient);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleSenderError() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.error(new RuntimeException("Sender error")));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleRepositoryError() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(FatalException.class)
                .verify();
    }

    @Test
    void shouldGetPayerFromCache() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.of(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS"))
                .verifyComplete();

        verify(payerRepository, never()).findByNitAndDigitalToken(anyString(), anyString());
    }

    @Test
    void shouldHandleCUMismatchValidation() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        payout.setCu("different-cu");
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(PayoutInvalidException.class)
                .verify();
    }

    @Test
    void shouldHandleTotalAmountMismatchValidation() {
        Payout payout = getDisbursement(BigDecimal.valueOf(150)); // Total doesn't match recipient sum
        payout.setRecipients(List.of(getRecipient("1", "key-1", BigDecimal.valueOf(100))));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(PayoutInvalidException.class)
                .verify();
    }

    @Test
    void shouldValidateRecipientWithNullAmount() {
        DisbursementRecipient recipient = getRecipient("1", "key-1", null);
        Payout payout = getDisbursement(BigDecimal.valueOf(0), recipient);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldValidateRecipientWithNegativeAmount() {
        DisbursementRecipient recipient = getRecipient("1", "key-1", BigDecimal.valueOf(-100));
        Payout payout = getDisbursement(BigDecimal.valueOf(-100), recipient);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldValidateRecipientWithZeroAmount() {
        DisbursementRecipient recipient = getRecipient("1", "key-1", BigDecimal.ZERO);
        Payout payout = getDisbursement(BigDecimal.ZERO, recipient);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleNullRecipientsList() {
        Payout payout = getDisbursement(BigDecimal.ZERO);
        payout.setRecipients(null);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(NullPointerException.class)
                .verify();
    }

    @Test
    void shouldHandleTransactionRepositoryError() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.error(new RuntimeException("Transaction save error")));
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleDisbursementRepositorySaveError() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.error(new RuntimeException("Disbursement save error")));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void shouldProcessMultipleRecipientsWithMixedValidation() {
        DisbursementRecipient validRecipient1 = getRecipient("1", "key1", BigDecimal.valueOf(30));
        DisbursementRecipient validRecipient2 = getRecipient("2", "key2", BigDecimal.valueOf(40));
        DisbursementRecipient invalidRecipient1 = getRecipient("", "key3", BigDecimal.valueOf(20)); // Empty serial
        DisbursementRecipient invalidRecipient2 = getRecipient("4", "", BigDecimal.valueOf(10)); // Empty key
        
        Payout payout = getDisbursement(BigDecimal.valueOf(100),
            validRecipient1, validRecipient2, invalidRecipient1, invalidRecipient2);
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> 
                    result.getStatus().equals("PARTIAL_SUCCESS") && 
                    result.getSuccessfulRecipients().size() == 2 && 
                    result.getFailedRecipients().size() == 2
                )
                .verifyComplete();
    }

    @Test
    void shouldHandleNullRecipientsInList() {
        DisbursementRecipient validRecipient = getRecipient("1", "key1", BigDecimal.valueOf(50));
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        List<DisbursementRecipient> recipientsList = new ArrayList<>();
        recipientsList.add(validRecipient);
        recipientsList.add(null);
        recipientsList.add(getRecipient("2", "key2", BigDecimal.valueOf(50)));
        payout.setRecipients(recipientsList); // Include null recipient
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> 
                    result.getStatus().equals("SUCCESS") && 
                    result.getSuccessfulRecipients().size() == 2
                )
                .verifyComplete();
    }

    @Test
    void shouldSetTransactionIdForRecipients() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        DisbursementRecipient recipient = payout.getRecipients().getFirst();
        assertNull(recipient.getTransactionId()); // Initially null
        
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS"))
                .verifyComplete();

        assertNotNull(recipient.getTransactionId()); // Should be set after processing
    }

    @Test
    void shouldCachePayerAfterDatabaseLookup() {
        Payout payout = getDisbursement(BigDecimal.valueOf(100));
        Payer payer = getPayer(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(payerRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(payer));
        when(payoutRepository.save(any(), any(), anyString())).thenReturn(Mono.empty());
        when(transactionRepository.save(any())).thenReturn(Mono.empty());
        when(payoutMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(payerUseCase.sendDisbursement(payout))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS"))
                .verifyComplete();

        verify(cacheGateway).put(payout.getDigitalToken(), payer);
    }

    private Payout getDisbursement(BigDecimal totalAmount, DisbursementRecipient... recipients) {
        return Payout.builder()
                .digitalToken("token-123")
                .nit("nit-123")
                .cu("cu-123")
                .originDateTime("2024-01-01T10:00:00")
                .dispersionDateTime("2024-01-01T10:30:00")
                .createdAtDateTime("2024-01-01T09:45:00")
                .dispersionReference("REF-123")
                .totalAmount(totalAmount)
                .recipients(recipients.length > 0 ? List.of(recipients) : List.of(getRecipient("1", "key-1", totalAmount)))
                .build();
    }

    private DisbursementRecipient getRecipient(String serial, String key, BigDecimal amount) {
        return DisbursementRecipient.builder()
                .serial(serial)
                .key(key)
                .amount(amount)
                .taxRate(BigDecimal.valueOf(0.19))
                .build();
    }

    private Payer getPayer(boolean isActive) {
        return Payer.builder()
                .name("Test Payer")
                .nit("nit-123")
                .digitalToken("token-123")
                .contact(Contact.builder().email("a@a.com").mobileNumber("123").country("co").townName("b").daneCode("1").postalCode("1").address("a").build())
                .account(Account.builder().cu("cu-123").fiid("1").typeAccount("a").accountNumber("1").ageAccount("1").build())
                .isActive(isActive)
                .build();
    }
}