package co.com.redeban.api;

import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.CustomException;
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
  void validateDisburserInfo_shouldReturnSuccessResponse() {
    String messageId = "MSG-123456";
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("100.00"));

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(messageId));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectNextMatches(response -> response.statusCode().equals(HttpStatus.resolve(CustomResponses.DISBURSEMENT_SENT.getHttpStatus())))
                .verifyComplete();

    verify(requestValidator, times(1)).validate(any(DisbursementValidateRequestDTO.class));
    verify(disburserUseCase, times(1)).sendDisbursement(any(Disbursement.class));
  }

  @Test
  void validateDisburserInfo_shouldPropagateValidationException() {
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("-100.00"));
    CustomException validationException = new CustomException(400, "Test Error Code", "Some validation failed");

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenThrow(validationException);

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);

    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(validationException))
                .verify();
  }

  @Test
  void validateDisburserInfo_shouldPropagateUseCaseException() {
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("100.00"));
    RuntimeException useCaseException = new RuntimeException("Use case error");

    when(serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)).thenReturn(Mono.just(requestDTO));
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.error(useCaseException));

    Mono<ServerResponse> result = handler.validateDisburserInfo(serverRequest);
    
    StepVerifier.create(result)
                .expectErrorMatches(error -> error.equals(useCaseException))
                .verify();
  }

}