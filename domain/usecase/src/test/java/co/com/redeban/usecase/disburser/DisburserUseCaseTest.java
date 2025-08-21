package co.com.redeban.usecase.disburser;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.disburser.Account;
import co.com.redeban.model.disburser.Contact;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.usecase.disburser.exception.DisbursementInvalidException;
import co.com.redeban.usecase.disburser.exception.DisburserInvalidException;
import co.com.redeban.usecase.disburser.exception.DisburserNotFoundException;
import co.com.redeban.usecase.disburser.exception.ExceptionResponses;
import co.com.redeban.usecase.disburser.exception.FatalException;
import co.com.redeban.usecase.disburser.util.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DisburserUseCaseTest {

  private static final String TEST_NIT = "test-nit";
  private static final String TEST_DIGITAL_TOKEN = "test-digital-token";
  private static final String TEST_MID = "test-mid";
  private static final String SUCCESS_MESSAGE_ID = "msg-123";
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
  private Disburser validDisburser;
  private Disburser invalidDisburser;
  private DisbursementRecipient validRecipient1;
  private DisbursementRecipient validRecipient2;
  private DisbursementRecipient invalidRecipient;
  private Contact validContact;
  private Account validAccount;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    validContact = Contact.builder()
                          .address("test-address")
                          .postalCode("test-postalCode")
                          .daneCode("test-daneCode")
                          .townName("test-townName")
                          .country("test-country")
                          .mobileNumber("test-mobileNumber")
                          .email("test@test.com")
                          .build();

    validAccount = Account.builder()
                          .cu(TEST_MID)
                          .fiid("test-fiid")
                          .typeAccount("CAHO")
                          .accountNumber("987654321")
                          .ageAccount("2025-08-01")
                          .build();

    validDisburser = Disburser.builder()
                              .name("Test Disburser")
                              .nit(TEST_NIT)
                              .digitalToken(TEST_DIGITAL_TOKEN)
                              .contact(validContact)
                              .account(validAccount)
                              .isActive(true)
                              .build();

    invalidDisburser = Disburser.builder()
                                .name("Test Disburser")
                                .nit(TEST_NIT)
                                .digitalToken(TEST_DIGITAL_TOKEN)
                                .contact(validContact)
                                .account(validAccount)
                                .isActive(false)
                                .build();

    validRecipient1 = DisbursementRecipient.builder()
                                           .serial("001")
                                           .key("@key1")
                                           .amount(new BigDecimal("100.00"))
                                           .taxRate(new BigDecimal("10.00"))
                                           .build();

    validRecipient2 = DisbursementRecipient.builder()
                                           .serial("002")
                                           .key("@key2")
                                           .amount(new BigDecimal("200.00"))
                                           .taxRate(new BigDecimal("10.00"))
                                           .build();

    invalidRecipient = DisbursementRecipient.builder()
                                            .serial("")
                                            .key("recipient-key-invalid")
                                            .amount(new BigDecimal("-10.00"))
                                            .taxRate(new BigDecimal("0.1"))
                                            .build();

    disbursement = Disbursement.builder()
                               .digitalToken(TEST_DIGITAL_TOKEN)
                               .nit(TEST_NIT)
                               .mid(TEST_MID)
                               .originDateTime("2025-08-20T15:00:00")
                               .totalAmount(new BigDecimal("300.00"))
                               .recipients(Arrays.asList(validRecipient1, validRecipient2))
                               .build();
  }

  @Test
  void shouldSuccessfullyProcessDisbursementWithAllValidRecipientsFromCache() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertNotNull(disbursementResult.getDisbursementId());
                  assertEquals(Constants.STATUS_SUCCESS, disbursementResult.getStatus());
                  assertEquals(2, disbursementResult.getSuccessfulRecipients().size());
                  assertTrue(disbursementResult.getFailedRecipients().isEmpty());

                  disbursementResult.getSuccessfulRecipients().forEach(recipient -> {
                    assertNotNull(recipient.getTransactionId());
                    assertEquals(SUCCESS_MESSAGE_ID, recipient.getMessageId());
                  });
                })
                .verifyComplete();

    verify(cacheGateway).get(TEST_DIGITAL_TOKEN);
    verify(disburserRepository, never()).findByNitAndDigitalToken(anyString(), anyString());
    verify(disbursementMessageSender, times(2)).send(any(DisbursementMessage.class));
    verify(logger, atLeastOnce()).info(anyString(), any(), any());
  }

  @Test
  void shouldSuccessfullyProcessDisbursementWithAllValidRecipientsFromRepository() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.empty());
    when(disburserRepository.findByNitAndDigitalToken(TEST_NIT, TEST_DIGITAL_TOKEN))
        .thenReturn(Mono.just(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertNotNull(disbursementResult.getDisbursementId());
                  assertEquals(Constants.STATUS_SUCCESS, disbursementResult.getStatus());
                  assertEquals(2, disbursementResult.getSuccessfulRecipients().size());
                  assertTrue(disbursementResult.getFailedRecipients().isEmpty());
                })
                .verifyComplete();

    verify(cacheGateway).get(TEST_DIGITAL_TOKEN);
    verify(disburserRepository).findByNitAndDigitalToken(TEST_NIT, TEST_DIGITAL_TOKEN);
    verify(cacheGateway).put(TEST_DIGITAL_TOKEN, validDisburser);
    verify(disbursementMessageSender, times(2)).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldThrowDisburserNotFoundExceptionWhenDisburserNotFoundInCacheAndRepository() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.empty());
    when(disburserRepository.findByNitAndDigitalToken(TEST_NIT, TEST_DIGITAL_TOKEN))
        .thenReturn(Mono.empty());

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisburserNotFoundException &&
                                            ((DisburserNotFoundException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSER_NOT_FOUND.getResponseCode())
                )
                .verify();

    verify(logger).error(anyString(), eq(TEST_DIGITAL_TOKEN));
  }

  @Test
  void shouldThrowDisburserInvalidExceptionWhenDisburserIsInactive() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(invalidDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisburserInvalidException &&
                                            ((DisburserInvalidException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSER_INVALID.getResponseCode())
                )
                .verify();

    verify(logger).error(anyString(), eq(invalidDisburser.toString()));
  }

  @Test
  void shouldThrowDisbursementInvalidExceptionWhenMidDoesNotMatch() {
    Account invalidAccount = validAccount.toBuilder().cu("different-mid").build();
    Disburser disburserWithDifferentMid = validDisburser.toBuilder().account(invalidAccount).build();
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(disburserWithDifferentMid));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisbursementInvalidException &&
                                            ((DisbursementInvalidException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSEMENT_INVALID.getResponseCode())
                )
                .verify();
  }

  @Test
  void shouldThrowDisbursementInvalidExceptionWhenTotalAmountDoesNotMatchRecipientsSum() {
    Disbursement invalidDisbursement = disbursement.toBuilder()
                                                   .totalAmount(BigDecimal.valueOf(500.0))
                                                   .build();
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(invalidDisbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof DisbursementInvalidException &&
                                            ((DisbursementInvalidException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSEMENT_INVALID.getResponseCode())
                )
                .verify();
  }

  @Test
  void shouldHandlePartialSuccessWhenSomeRecipientsFailValidation() {
    List<DisbursementRecipient> mixedRecipients = Arrays.asList(validRecipient1, invalidRecipient);
    Disbursement mixedDisbursement = disbursement.toBuilder()
                                                 .recipients(mixedRecipients)
                                                 .totalAmount(BigDecimal.valueOf(90.0))
                                                 .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(mixedDisbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_PARTIAL, disbursementResult.getStatus());
                  assertEquals(1, disbursementResult.getSuccessfulRecipients().size());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());

                  DisburserUseCase.RecipientError error = disbursementResult.getFailedRecipients().getFirst();
                  assertNotNull(error.getErrorCode());
                  assertNotNull(error.getErrorMessage());
                  assertTrue(error.getErrorCode().contains("SERIAL_INVALID"));
                  assertTrue(error.getErrorCode().contains("AMOUNT_NOT_POSITIVE"));
                })
                .verifyComplete();

    verify(disbursementMessageSender, times(1)).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldHandleCompleteFailureWhenAllRecipientsFailValidation() {
    List<DisbursementRecipient> invalidRecipients = Collections.singletonList(invalidRecipient);
    Disbursement failedDisbursement = disbursement.toBuilder()
                                                  .recipients(invalidRecipients)
                                                  .totalAmount(BigDecimal.valueOf(-10.0))
                                                  .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(failedDisbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_FAILED, disbursementResult.getStatus());
                  assertTrue(disbursementResult.getSuccessfulRecipients().isEmpty());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());
                })
                .verifyComplete();

    verify(disbursementMessageSender, never()).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldHandlePartialSuccessWhenMessageSendingFailsForSomeRecipients() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class)))
        .thenReturn(Mono.just(SUCCESS_MESSAGE_ID))
        .thenReturn(Mono.error(new RuntimeException("Message sending failed")));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_PARTIAL, disbursementResult.getStatus());
                  assertEquals(1, disbursementResult.getSuccessfulRecipients().size());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());

                  DisburserUseCase.RecipientError error = disbursementResult.getFailedRecipients().getFirst();
                  assertEquals(ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getResponseCode(),
                               error.getErrorCode());
                })
                .verifyComplete();

    verify(disbursementMessageSender, times(2)).send(any(DisbursementMessage.class));
  }

  @Test
  void shouldThrowFatalExceptionWhenRepositoryFails() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.empty());
    when(disburserRepository.findByNitAndDigitalToken(TEST_NIT, TEST_DIGITAL_TOKEN))
        .thenReturn(Mono.error(new RuntimeException("Repository connection failed")));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                                        throwable instanceof FatalException &&
                                            ((FatalException) throwable).getCustomStatusCode().equals(
                                                ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getResponseCode())
                )
                .verify();

    verify(logger).error(anyString(), eq(TEST_DIGITAL_TOKEN), anyString());
  }

  @Test
  void shouldHandleNullRecipientValidation() {
    List<DisbursementRecipient> recipientsWithNull = Arrays.asList(validRecipient1, null);
    Disbursement disbursementWithNull = disbursement.toBuilder()
                                                    .recipients(recipientsWithNull)
                                                    .totalAmount(BigDecimal.valueOf(100.0))
                                                    .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursementWithNull);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_SUCCESS, disbursementResult.getStatus());
                  assertEquals(1, disbursementResult.getSuccessfulRecipients().size());
                  assertTrue(disbursementResult.getFailedRecipients().isEmpty());

                })
                .verifyComplete();
  }

  @Test
  void shouldHandleRecipientWithNullAmount() {
    DisbursementRecipient recipientWithNullAmount = validRecipient1.toBuilder()
                                                                   .amount(null)
                                                                   .build();
    List<DisbursementRecipient> recipients = Collections.singletonList(recipientWithNullAmount);
    Disbursement disbursementWithNullAmount = disbursement.toBuilder()
                                                          .recipients(recipients)
                                                          .totalAmount(BigDecimal.ZERO)
                                                          .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursementWithNullAmount);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_FAILED, disbursementResult.getStatus());
                  assertTrue(disbursementResult.getSuccessfulRecipients().isEmpty());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());

                  DisburserUseCase.RecipientError error = disbursementResult.getFailedRecipients().getFirst();
                  assertEquals("AMOUNT_NULL", error.getErrorCode());
                })
                .verifyComplete();
  }

  @Test
  void shouldHandleRecipientWithZeroAmount() {
    DisbursementRecipient recipientWithZeroAmount = validRecipient1.toBuilder()
                                                                   .amount(BigDecimal.ZERO)
                                                                   .build();
    List<DisbursementRecipient> recipients = Collections.singletonList(recipientWithZeroAmount);
    Disbursement disbursementWithZeroAmount = disbursement.toBuilder()
                                                          .recipients(recipients)
                                                          .totalAmount(BigDecimal.ZERO)
                                                          .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursementWithZeroAmount);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_FAILED, disbursementResult.getStatus());
                  assertTrue(disbursementResult.getSuccessfulRecipients().isEmpty());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());

                  DisburserUseCase.RecipientError error = disbursementResult.getFailedRecipients().getFirst();
                  assertEquals("AMOUNT_NOT_POSITIVE", error.getErrorCode());
                })
                .verifyComplete();
  }

  @Test
  void shouldHandleRecipientWithBlankFields() {
    DisbursementRecipient recipientWithBlankFields = DisbursementRecipient.builder()
                                                                          .serial("   ")
                                                                          .key("   ")
                                                                          .amount(BigDecimal.valueOf(10.0))
                                                                          .taxRate(BigDecimal.valueOf(0.1))
                                                                          .build();
    List<DisbursementRecipient> recipients = Collections.singletonList(recipientWithBlankFields);
    Disbursement disbursementWithBlankFields = disbursement.toBuilder()
                                                           .recipients(recipients)
                                                           .totalAmount(BigDecimal.valueOf(10.0))
                                                           .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursementWithBlankFields);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_FAILED, disbursementResult.getStatus());
                  assertTrue(disbursementResult.getSuccessfulRecipients().isEmpty());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());

                  DisburserUseCase.RecipientError error = disbursementResult.getFailedRecipients().getFirst();
                  assertTrue(error.getErrorCode().contains("SERIAL_INVALID"));
                  assertTrue(error.getErrorCode().contains("KEY_INVALID"));
                })
                .verifyComplete();
  }

  @Test
  void shouldValidateDisburserInfoWithNullAmounts() {
    DisbursementRecipient recipientWithNullAmount = validRecipient1.toBuilder()
                                                                   .amount(null)
                                                                   .build();
    List<DisbursementRecipient> recipients = Arrays.asList(validRecipient2, recipientWithNullAmount);
    Disbursement disbursementWithMixedAmounts = disbursement.toBuilder()
                                                            .recipients(recipients)
                                                            .totalAmount(BigDecimal.valueOf(200.0))
                                                            .build();

    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursementWithMixedAmounts);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  assertEquals(Constants.STATUS_PARTIAL, disbursementResult.getStatus());
                  assertEquals(1, disbursementResult.getSuccessfulRecipients().size());
                  assertEquals(1, disbursementResult.getFailedRecipients().size());
                })
                .verifyComplete();
  }

  @Test
  void shouldVerifyTransactionIdsAreSetForAllRecipients() {
    when(cacheGateway.get(TEST_DIGITAL_TOKEN)).thenReturn(Optional.of(validDisburser));
    when(disbursementMessageSender.send(any(DisbursementMessage.class))).thenReturn(Mono.just(SUCCESS_MESSAGE_ID));

    Mono<DisburserUseCase.DisbursementResult> result = disburserUseCase.sendDisbursement(disbursement);

    StepVerifier.create(result)
                .assertNext(disbursementResult -> {
                  disbursement.getRecipients().forEach(recipient -> {
                    assertNotNull(recipient.getTransactionId());
                  });

                  disbursementResult.getSuccessfulRecipients().forEach(recipient -> {
                    assertNotNull(recipient.getTransactionId());
                  });
                })
                .verifyComplete();
  }
}
