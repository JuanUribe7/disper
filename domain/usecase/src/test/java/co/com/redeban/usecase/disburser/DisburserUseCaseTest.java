package co.com.redeban.usecase.disburser;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursement.gateways.DisbursementRepository;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.disburser.Account;
import co.com.redeban.model.disburser.Contact;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.usecase.disburser.exception.DisburserInvalidException;
import co.com.redeban.usecase.disburser.exception.DisburserNotFoundException;
import co.com.redeban.usecase.disburser.exception.FatalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisburserUseCaseTest {

    @Mock
    private DisburserRepository disburserRepository;
    @Mock
    private DisbursementRepository disbursementRepository;
    @Mock
    private DisbursementMessageSender disbursementMessageSender;
    @Mock
    private CacheGateway cacheGateway;
    @Mock
    private Logger logger;

    private DisburserUseCase disburserUseCase;

    @BeforeEach
    void setUp() {
        disburserUseCase = new DisburserUseCase(disburserRepository, disbursementRepository, disbursementMessageSender, cacheGateway, logger);
    }

    @Test
    void shouldProcessDisbursementSuccessfully() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));
        Disburser disburser = getDisburser(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(disburser));
        when(disbursementRepository.save(any(), any())).thenReturn(Mono.empty());
        when(disbursementMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS") && result.getSuccessfulRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldReturnDisburserNotFound() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.empty());

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectError(DisburserNotFoundException.class)
                .verify();
    }

    @Test
    void shouldReturnDisburserInvalid() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));
        Disburser disburser = getDisburser(false); // Invalid disburser

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(disburser));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectError(DisburserInvalidException.class)
                .verify();
    }

    @Test
    void shouldReturnPartialSuccessWhenOneRecipientFails() {
        DisbursementRecipient recipient1 = getRecipient("1", "key1", BigDecimal.valueOf(50));
        DisbursementRecipient recipient2 = getRecipient("2", "", BigDecimal.valueOf(50)); // Invalid key
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100), recipient1, recipient2);
        Disburser disburser = getDisburser(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(disburser));
        when(disbursementRepository.save(any(), any())).thenReturn(Mono.empty());
        when(disbursementMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectNextMatches(result -> result.getStatus().equals("PARTIAL_SUCCESS") && result.getSuccessfulRecipients().size() == 1 && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldReturnFailedWhenAllRecipientsFail() {
        DisbursementRecipient recipient = getRecipient("", "", BigDecimal.valueOf(100)); // Invalid serial and key but valid amount
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100), recipient);
        Disburser disburser = getDisburser(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(disburser));
        when(disbursementRepository.save(any(), any())).thenReturn(Mono.empty());

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleSenderError() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));
        Disburser disburser = getDisburser(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.just(disburser));
        when(disbursementRepository.save(any(), any())).thenReturn(Mono.empty());
        when(disbursementMessageSender.send(any())).thenReturn(Mono.error(new RuntimeException("Sender error")));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectNextMatches(result -> result.getStatus().equals("FAILED") && result.getFailedRecipients().size() == 1)
                .verifyComplete();
    }

    @Test
    void shouldHandleRepositoryError() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));

        when(cacheGateway.get(anyString())).thenReturn(Optional.empty());
        when(disburserRepository.findByNitAndDigitalToken(anyString(), anyString())).thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectError(FatalException.class)
                .verify();
    }

    @Test
    void shouldGetDisburserFromCache() {
        Disbursement disbursement = getDisbursement(BigDecimal.valueOf(100));
        Disburser disburser = getDisburser(true);

        when(cacheGateway.get(anyString())).thenReturn(Optional.of(disburser));
        when(disbursementRepository.save(any(), any())).thenReturn(Mono.empty());
        when(disbursementMessageSender.send(any())).thenReturn(Mono.just("message-id"));

        StepVerifier.create(disburserUseCase.sendDisbursement(disbursement))
                .expectNextMatches(result -> result.getStatus().equals("SUCCESS"))
                .verifyComplete();

        verify(disburserRepository, never()).findByNitAndDigitalToken(anyString(), anyString());
    }

    private Disbursement getDisbursement(BigDecimal totalAmount, DisbursementRecipient... recipients) {
        return Disbursement.builder()
                .digitalToken("token-123")
                .nit("nit-123")
                .mid("cu-123")
                .totalAmount(totalAmount)
                .recipients(recipients.length > 0 ? List.of(recipients) : List.of(getRecipient("1", "key-1", totalAmount)))
                .build();
    }

    private DisbursementRecipient getRecipient(String serial, String key, BigDecimal amount) {
        return DisbursementRecipient.builder()
                .serial(serial)
                .key(key)
                .amount(amount)
                .build();
    }

    private Disburser getDisburser(boolean isActive) {
        return Disburser.builder()
                .name("Test Disburser")
                .nit("nit-123")
                .digitalToken("token-123")
                .contact(Contact.builder().email("a@a.com").mobileNumber("123").country("co").townName("b").daneCode("1").postalCode("1").address("a").build())
                .account(Account.builder().cu("cu-123").fiid("1").typeAccount("a").accountNumber("1").ageAccount("1").build())
                .isActive(isActive)
                .build();
    }
}