package co.com.redeban.usecase.disburser;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.usecase.disburser.exception.DisbursementInvalidException;
import co.com.redeban.usecase.disburser.exception.DisburserNotFoundException;
import co.com.redeban.usecase.disburser.exception.ExceptionResponses;
import co.com.redeban.usecase.disburser.exception.FatalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class DisburserUseCaseTest {

  @Mock
  private DisburserRepository disburserRepository;

  @Mock
  private CacheGateway cacheGateway;

  @Mock
  private DisbursementMessageSender disbursementMessageSender;

  @Mock
  private Logger logger;

  @InjectMocks
  private DisburserUseCase disburserUseCase;

  private Disbursement disbursement;
  private Disburser disburser;
  private static final String TEST_KEY = "test-key";
  private static final String SUCCESS_RESPONSE = "success";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    disbursement = Disbursement.builder()
                               .key(TEST_KEY)
                               .sourceAccount("1234567890")
                               .destinationAccount("0987654321")
                               .amount(BigDecimal.valueOf(100.0))
                               .build();

    disburser = Disburser.builder()
                         .key(TEST_KEY)
                         .nit("test-nit")
                         .uniqueCode("test-unique-code")
                         .bankAccountNumber("1234567890")
                         .bankName("Test Bank")
                         .merchantName("Test Merchant")
                         .email("test@test.com")
                         .build();
  }

  @Test
  void shouldSuccessfullySendDisbursementWhenDisburserFoundInRepository() {
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.empty());
    when(disburserRepository.findByKey(TEST_KEY)).thenReturn(Mono.just(disburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_RESPONSE));

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectNext(SUCCESS_RESPONSE)
                .verifyComplete();

    verify(cacheGateway).get(TEST_KEY);
    verify(disburserRepository).findByKey(TEST_KEY);
    verify(cacheGateway).put(eq(TEST_KEY), any(Disburser.class));
    verify(disbursementMessageSender).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldSuccessfullySendDisbursementWhenDisburserFoundInCache() {
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.of(disburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_RESPONSE));

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectNext(SUCCESS_RESPONSE)
                .verifyComplete();

    verify(cacheGateway).get(TEST_KEY);
    verify(disburserRepository, never()).findByKey(anyString());
    verify(disbursementMessageSender).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldThrowDisburserNotFoundExceptionWhenDisburserNotFound() {
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.empty());
    when(disburserRepository.findByKey(TEST_KEY)).thenReturn(Mono.empty());

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisburserNotFoundException &&
                                            ((DisburserNotFoundException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSER_NOT_FOUND.getCustomStatusCode())
                )
                .verify();
  }

  @Test
  void shouldThrowDisbursementInvalidExceptionWhenAccountNumberDoesNotMatch() {
    Disburser invalidDisburser = disburser.toBuilder().bankAccountNumber("different-account").build();
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.of(invalidDisburser));

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisbursementInvalidException &&
                                            ((DisbursementInvalidException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSEMENT_INVALID.getCustomStatusCode())
                )
                .verify();
  }

  @Test
  void shouldThrowFatalExceptionWhenMessageSendingFails() {
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.of(disburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class)))
        .thenReturn(Mono.error(new RuntimeException("Send failed")));

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof FatalException &&
                                            ((FatalException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getCustomStatusCode())
                )
                .verify();
  }

  @Test
  void shouldThrowFatalExceptionWhenRepositoryFails() {
    when(cacheGateway.get(TEST_KEY)).thenReturn(Optional.empty());
    when(disburserRepository.findByKey(TEST_KEY))
        .thenReturn(Mono.error(new RuntimeException("Repository failed")));

    Mono<String> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof FatalException &&
                                            ((FatalException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getCustomStatusCode())
                )
                .verify();
  }
}
