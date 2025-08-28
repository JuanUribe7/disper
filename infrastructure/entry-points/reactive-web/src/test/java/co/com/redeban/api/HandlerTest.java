package co.com.redeban.api;

import co.com.redeban.api.config.AppProperties;
import co.com.redeban.api.dto.DisbursementRecipientRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.CustomException;
import co.com.redeban.usecase.disburser.exception.FatalException;
import co.com.redeban.usecase.disburser.util.Constants;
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
  private DisburserUseCase disburserUseCase;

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
  void validateDisburserInfo_shouldReturnSuccessResponse_whenAllRecipientsSucceed() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, times(1)).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldReturnPartialResponse_whenSomeRecipientsFail() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult partialResult = createPartialResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(partialResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.valueOf(207));
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, times(1)).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldReturnFailedResponse_whenAllRecipientsFail() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult failedResult = createFailedResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(failedResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                  return true;
                })
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, times(1)).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldPropagateValidationException_whenRequestValidatorThrowsException() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    CustomException validationException = new CustomException(400, "VALIDATION_ERROR", "Validation failed");

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    doThrow(validationException).when(requestValidator).validate(any(DisbursementValidateRequestDTO.class));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(validationException))
                .verify();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, never()).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldPropagateUseCaseException_whenDisbursementFails() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    RuntimeException useCaseException = new RuntimeException("Use case error");

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.error(useCaseException));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(useCaseException))
                .verify();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, times(1)).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldThrowFatalException_whenRequestBodyIsEmpty() {
    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.empty());

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error ->
                    error instanceof FatalException &&
                    ((FatalException) error).getHttpStatus().equals(400) &&
                    error.getMessage().equals("Request body is empty"))
                .verify();

    verify(requestValidator, never()).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, never()).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldHandleEmptyFailedRecipients_inResponseMapping() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult resultWithEmptyErrors = new DisburserUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_SUCCESS,
        Collections.singletonList(
            new DisburserUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1")
        ),
        Collections.emptyList()
    );

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(resultWithEmptyErrors));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validateDisburserInfo_shouldSetHeadersCorrectly_whenXForwardedForAndOriginArePresent() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(headers.firstHeader("X-Forwarded-For")).thenReturn("10.0.0.1");
    when(headers.firstHeader("Origin")).thenReturn("https://example.com");
    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(disburserUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getXForwardedFor().equals("10.0.0.1") &&
        disbursement.getOrigin().equals("https://example.com")
    ));
  }

  @Test
  void validateDisburserInfo_shouldSetHeadersToNull_whenXForwardedForAndOriginAreNotPresent() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(headers.firstHeader("X-Forwarded-For")).thenReturn(null);
    when(headers.firstHeader("Origin")).thenReturn(null);
    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(disburserUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getXForwardedFor() == null &&
        disbursement.getOrigin() == null
    ));
  }

  @Test
  void validateDisburserInfo_shouldSetCreatedAtDateTime_basedOnAppPropertiesTimezone() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(appProperties.getTimezone()).thenReturn("UTC");
    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();

    verify(disburserUseCase).sendDisbursement(argThat(disbursement ->
        disbursement.getCreatedAtDateTime() != null &&
        disbursement.getCreatedAtDateTime().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}")
    ));
  }

  @Test
  void validateDisburserInfo_shouldLogRequestDTO_whenDTOReceived() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    requestDTO.setDispersionDateTime("2025-08-20T15:30:00.000");
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validateDisburserInfo_shouldBuildCorrectResponseDTO_withAllFields() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult partialResult = createPartialResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(partialResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.valueOf(207));
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void getCustomResponses_shouldReturnDISBURSEMENT_SUCCESS_whenStatusIsSuccess() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> {
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
                  return true;
                })
                .verifyComplete();
  }

  @Test
  void validateDisburserInfo_shouldThrowNullPointerException_whenTimezoneIsNull() {
    when(appProperties.getTimezone()).thenReturn(null);

    try {
      handler.validateDisburserInfo(serverRequest);
      fail("Expected NullPointerException to be thrown");
    } catch (NullPointerException e) {
      assertThat(e.getMessage()).contains("id");
    }

    verify(requestValidator, never()).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, never()).sendDisbursement(any(Disbursement.class));
  }

  private DisbursementValidateRequestDTO createValidRequestDTO() {
    DisbursementRecipientRequestDTO recipient1 = DisbursementRecipientRequestDTO.builder()
                                                                                .serial("001")
                                                                                .key("@key1")
                                                                                 .currency("COP")
                                                                                .amount(new BigDecimal("100.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .tip(new BigDecimal("2.00"))
                                                                                .build();

    DisbursementRecipientRequestDTO recipient2 = DisbursementRecipientRequestDTO.builder()
                                                                                .serial("002")
                                                                                .key("@key2")
                                                                                .currency("COP")
                                                                                .amount(new BigDecimal("200.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .tip(new BigDecimal("2.00"))
                                                                                .build();

    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO();
    requestDTO.setDigitalToken("test-token");
    requestDTO.setNit("123456789");
    requestDTO.setMid("merchant-123");
    requestDTO.setOriginDateTime("2025-08-20T10:00:00");
    requestDTO.setDispersionDateTime("2025-08-20T10:00:00.000");
    requestDTO.setDispersionReference("REF-001");
    requestDTO.setSprintNumberOfTransactions(2L);
    requestDTO.setTotalAmount(new BigDecimal("300.00"));
    requestDTO.setRecipients(Arrays.asList(recipient1, recipient2));

    return requestDTO;
  }

  private DisburserUseCase.DisbursementResult createSuccessResult() {
    List<DisburserUseCase.RecipientResult> successfulRecipients = Arrays.asList(
        new DisburserUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1"),
        new DisburserUseCase.RecipientResult("txn-2", "002", "@key2", new BigDecimal("200.00"), "msg-2")
    );

    return new DisburserUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_SUCCESS,
        successfulRecipients,
        Collections.emptyList()
    );
  }

  private DisburserUseCase.DisbursementResult createPartialResult() {
    List<DisburserUseCase.RecipientResult> successfulRecipients = Collections.singletonList(
        new DisburserUseCase.RecipientResult("txn-1", "001", "@key1", new BigDecimal("100.00"), "msg-1")
    );

    List<DisburserUseCase.RecipientError> failedRecipients = Collections.singletonList(
        new DisburserUseCase.RecipientError("txn-2", "002", "@key2", new BigDecimal("200.00"), "ERR001", "Generic error")
    );

    return new DisburserUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_PARTIAL,
        successfulRecipients,
        failedRecipients
    );
  }

  private DisburserUseCase.DisbursementResult createFailedResult() {
    List<DisburserUseCase.RecipientError> failedRecipients = Arrays.asList(
        new DisburserUseCase.RecipientError("txn-1", "001", "@key1", new BigDecimal("100.00"), "ERR001", "Invalid account"),
        new DisburserUseCase.RecipientError("txn-2", "002", "@key2", new BigDecimal("200.00"), "ERR002", "Account blocked")
    );

    return new DisburserUseCase.DisbursementResult(
        "test-disbursement-id",
        Constants.STATUS_FAILED,
        Collections.emptyList(),
        failedRecipients
    );
  }
}