package co.com.redeban.api;

import co.com.redeban.api.dto.DisbursementRecipientRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.CustomException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HandlerTest {

  @Mock
  private DisburserUseCase disburserUseCase;

  @Mock
  private RequestValidator requestValidator;

  @Mock
  private ServerRequest serverRequest;

  @InjectMocks
  private Handler handler;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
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
                  assertThat(response.statusCode()).isEqualTo(HttpStatus.MULTI_STATUS);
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
  void validateDisburserInfo_shouldPropagateValidationException() {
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
  void validateDisburserInfo_shouldPropagateUseCaseException() {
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
  void validateDisburserInfo_shouldHandleEmptyFailedRecipients() {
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

  private DisbursementValidateRequestDTO createValidRequestDTO() {
    DisbursementRecipientRequestDTO recipient1 = DisbursementRecipientRequestDTO.builder()
                                                                                .serial("001")
                                                                                .key("@key1")
                                                                                .amount(new BigDecimal("100.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .build();

    DisbursementRecipientRequestDTO recipient2 = DisbursementRecipientRequestDTO.builder()
                                                                                .serial("002")
                                                                                .key("@key2")
                                                                                .amount(new BigDecimal("200.00"))
                                                                                .taxRate(new BigDecimal("10.00"))
                                                                                .build();

    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO();
    requestDTO.setDigitalToken("test-token");
    requestDTO.setNit("123456789");
    requestDTO.setMid("merchant-123");
    requestDTO.setOriginDateTime("2025-08-20T10:00:00");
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

