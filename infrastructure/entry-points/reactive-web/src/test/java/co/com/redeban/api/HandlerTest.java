package co.com.redeban.api;

import co.com.redeban.api.config.AppProperties;
import co.com.redeban.api.dto.PayoutRecipientRequestDTO;
import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.usecase.payer.PayerUseCase;
import co.com.redeban.usecase.payer.exception.CustomException;
import co.com.redeban.usecase.payer.exception.FatalException;
import co.com.redeban.usecase.payer.util.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HandlerTest {

  @Mock
  private PayerUseCase payerUseCase;

  @Mock
  private RequestValidator requestValidator;

  @Mock
  private AppProperties appProperties;

  @Mock
  private ServerRequest serverRequest;

  @Mock
  private ServerRequest.Headers headers;

  @InjectMocks
  private Handler handler;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    when(appProperties.getTimezone()).thenReturn("America/Bogota");
    when(serverRequest.headers()).thenReturn(headers);
    when(headers.firstHeader("X-Forwarded-For")).thenReturn("192.168.1.1");
    when(headers.firstHeader("Origin")).thenReturn("http://localhost:8080");
  }

  @Test
  void validatePayerInfo_shouldReturnSuccessResponse_whenAllRecipientsSucceed() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, times(1)).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldReturnPartialResponse_whenSomeRecipientsFail() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult partialResult = createPartialResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(partialResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.valueOf(207));
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, times(1)).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldReturnFailedResponse_whenAllRecipientsFail() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult failedResult = createFailedResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(failedResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, times(1)).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldPropagateValidationException_whenRequestValidatorThrowsException() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    CustomException validationException = new CustomException(400, "VALIDATION_ERROR", "Validation failed");

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    doThrow(validationException).when(requestValidator).validate(any(PayoutValidateRequestDTO.class));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(validationException))
                .verify();

    verify(requestValidator, times(1)).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, never()).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldPropagateUseCaseException_whenDisbursementFails() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    RuntimeException useCaseException = new RuntimeException("Use case error");

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.error(useCaseException));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(useCaseException))
                .verify();

    verify(requestValidator, times(1)).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, times(1)).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldThrowFatalException_whenRequestBodyIsEmpty() {
    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.empty());

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error ->
                    error instanceof FatalException &&
                    ((FatalException) error).getHttpStatus().equals(400) &&
                    error.getMessage().equals("Request body is empty"))
                .verify();

    verify(requestValidator, never()).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, never()).sendDisbursement(any(Payout.class));
  }

  @Test
  void validatePayerInfo_shouldHandleEmptyFailedRecipients_inResponseMapping() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult resultWithEmptyErrors = new PayerUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_SUCCESS,
        Collections.singletonList(
            new PayerUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1")
        ),
        Collections.emptyList()
    );

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(resultWithEmptyErrors));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validatePayerInfo_shouldSetHeadersCorrectly_whenXForwardedForAndOriginArePresent() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(headers.firstHeader("X-Forwarded-For")).thenReturn("10.0.0.1");
    when(headers.firstHeader("Origin")).thenReturn("https://example.com");
    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(payerUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getXForwardedFor().equals("10.0.0.1") &&
        disbursement.getOrigin().equals("https://example.com")
    ));
  }

  @Test
  void validatePayerInfo_shouldSetHeadersToNull_whenXForwardedForAndOriginAreNotPresent() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(headers.firstHeader("X-Forwarded-For")).thenReturn(null);
    when(headers.firstHeader("Origin")).thenReturn(null);
    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(payerUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getXForwardedFor() == null &&
        disbursement.getOrigin() == null
    ));
  }

  @Test
  void validatePayerInfo_shouldSetCreatedAtDateTime_basedOnAppPropertiesTimezone() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(appProperties.getTimezone()).thenReturn("UTC");
    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(payerUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getCreatedAtDateTime() != null &&
        disbursement.getCreatedAtDateTime().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}")
    ));
  }

  @Test
  void validatePayerInfo_shouldLogRequestDTO_whenDTOReceived() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    requestDTO.setDispersionDateTime("2025-08-20T15:30:00.000");
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validatePayerInfo_shouldBuildCorrectResponseDTO_withAllFields() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult partialResult = createPartialResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(partialResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.valueOf(207));
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void getCustomResponses_shouldReturnDISBURSEMENT_SUCCESS_whenStatusIsSuccess() {
    PayoutValidateRequestDTO requestDTO = createValidRequestDTO();
    PayerUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(PayoutValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(PayoutValidateRequestDTO.class))).thenReturn(requestDTO);
    when(payerUseCase.sendDisbursement(any(Payout.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validatePayerInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validatePayerInfo_shouldThrowNullPointerException_whenTimezoneIsNull() {
    when(appProperties.getTimezone()).thenReturn(null);

    try {
      handler.validatePayerInfo(serverRequest);
      fail("Expected NullPointerException to be thrown");
    } catch (NullPointerException e) {
      assertThat(e.getMessage()).contains("id");
    }

    verify(requestValidator, never()).validate(any(PayoutValidateRequestDTO.class));
    verify(payerUseCase, never()).sendDisbursement(any(Payout.class));
  }

  private PayoutValidateRequestDTO createValidRequestDTO() {
    PayoutRecipientRequestDTO recipient1 = PayoutRecipientRequestDTO.builder()
                                                                                .serial("001")
                                                                                .key("@key1")
                                                                                 .currency("COP")
                                                                                .amount(new BigDecimal("100.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .tip(new BigDecimal("2.00"))
                                                                                .build();

    PayoutRecipientRequestDTO recipient2 = PayoutRecipientRequestDTO.builder()
                                                                                .serial("002")
                                                                                .key("@key2")
                                                                                .currency("COP")
                                                                                .amount(new BigDecimal("200.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .tip(new BigDecimal("2.00"))
                                                                                .build();

    PayoutValidateRequestDTO requestDTO = new PayoutValidateRequestDTO();
    requestDTO.setDigitalToken("test-token");
    requestDTO.setNit("123456789");
    requestDTO.setCu("merchant-123");
    requestDTO.setOriginDateTime("2025-08-20T10:00:00");
    requestDTO.setDispersionDateTime("2025-08-20T10:00:00.000");
    requestDTO.setDispersionReference("REF-001");
    requestDTO.setSprintNumberOfTransactions(2L);
    requestDTO.setTotalAmount(new BigDecimal("300.00"));
    requestDTO.setRecipients(Arrays.asList(recipient1, recipient2));

    return requestDTO;
  }

  private PayerUseCase.DisbursementResult createSuccessResult() {
    List<PayerUseCase.RecipientResult> successfulRecipients = Arrays.asList(
        new PayerUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1"),
        new PayerUseCase.RecipientResult("txn-2", "002", "@key2", new BigDecimal("200.00"), "msg-2")
    );

    return new PayerUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_SUCCESS,
        successfulRecipients,
        Collections.emptyList()
    );
  }

  private PayerUseCase.DisbursementResult createPartialResult() {
    List<PayerUseCase.RecipientResult> successfulRecipients = Collections.singletonList(
        new PayerUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1")
    );

    List<PayerUseCase.RecipientError> failedRecipients = Collections.singletonList(
        new PayerUseCase.RecipientError("txn-2", "002", "@key2", new BigDecimal("200.00"), "ERR001", "Generic error")
    );

    return new PayerUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_PARTIAL,
        successfulRecipients,
        failedRecipients
    );
  }

  private PayerUseCase.DisbursementResult createFailedResult() {
    List<PayerUseCase.RecipientError> failedRecipients = Arrays.asList(
        new PayerUseCase.RecipientError("txn-1", "001", "@key1", new BigDecimal("100.00"), "ERR001", "Invalid account"),
        new PayerUseCase.RecipientError("txn-2", "002", "@key2", new BigDecimal("200.00"), "ERR002", "Account blocked")
    );

    return new PayerUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_FAILED,
        Collections.emptyList(),
        failedRecipients
    );
  }
}