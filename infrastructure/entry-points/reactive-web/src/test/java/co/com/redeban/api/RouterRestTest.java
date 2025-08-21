package co.com.redeban.api;

import co.com.redeban.api.dto.DisbursementRecipientRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateResponseDTO;
import co.com.redeban.api.exceptionhandler.CustomAttributes;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.exceptionhandler.GlobalExceptionHandler;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.CustomException;
import co.com.redeban.usecase.disburser.util.Constants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {
    RouterRest.class,
    Handler.class,
    GlobalExceptionHandler.class,
    CustomAttributes.class,
    RouterRestTest.TestConfig.class})
@WebFluxTest
class RouterRestTest {

  @Autowired
  private WebTestClient webTestClient;

  @MockitoBean
  private DisburserUseCase disburserUseCase;

  @MockitoBean
  private RequestValidator requestValidator;

  @Test
  void shouldReturnSuccessfulResponseWhenAllRecipientsSucceed() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isEqualTo(CustomResponses.DISBURSEMENT_SUCCESS.getHttpStatus())
                 .expectBody(DisbursementValidateResponseDTO.class)
                 .value(response -> {
                   assertThat(response.getResponseCode()).isEqualTo(CustomResponses.DISBURSEMENT_SUCCESS.getResponseCode());
                   assertThat(response.getMessage()).isEqualTo(CustomResponses.DISBURSEMENT_SUCCESS.getMessage());
                   assertThat(response.getData()).hasSize(2);
                   assertThat(response.getErrors()).isNull();
                   assertThat(response.getRequestId()).isEqualTo("test-disbursement-id");
                   assertThat(response.getTimestamp()).isNotNull();
                 });
  }

  @Test
  void shouldReturnPartialResponseWhenSomeRecipientsFail() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult partialResult = createPartialResult();

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(partialResult));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isEqualTo(CustomResponses.DISBURSEMENT_PARTIAL.getHttpStatus())
                 .expectBody(DisbursementValidateResponseDTO.class)
                 .value(response -> {
                   assertThat(response.getResponseCode()).isEqualTo(CustomResponses.DISBURSEMENT_PARTIAL.getResponseCode());
                   assertThat(response.getMessage()).isEqualTo(CustomResponses.DISBURSEMENT_PARTIAL.getMessage());
                   assertThat(response.getData()).hasSize(1);
                   assertThat(response.getErrors()).hasSize(1);
                   assertThat(response.getRequestId()).isEqualTo("test-disbursement-id");
                 });
  }

  @Test
  void shouldReturnFailedResponseWhenAllRecipientsFail() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult failedResult = createFailedResult();

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(failedResult));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isEqualTo(CustomResponses.DISBURSEMENT_FAILED.getHttpStatus())
                 .expectBody(DisbursementValidateResponseDTO.class)
                 .value(response -> {
                   assertThat(response.getResponseCode()).isEqualTo(CustomResponses.DISBURSEMENT_FAILED.getResponseCode());
                   assertThat(response.getMessage()).isEqualTo(CustomResponses.DISBURSEMENT_FAILED.getMessage());
                   assertThat(response.getData()).isEmpty();
                   assertThat(response.getErrors()).hasSize(2);
                   assertThat(response.getRequestId()).isEqualTo("test-disbursement-id");
                 });
  }

  @Test
  void shouldHandleValidationErrors() {
    DisbursementValidateRequestDTO requestDTO = createInvalidRequestDTO();
    CustomException validationException = new CustomException(400, "VALIDATION_ERROR", "Some validation failed");

    doThrow(validationException).when(requestValidator).validate(any(DisbursementValidateRequestDTO.class));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isBadRequest()
                 .expectBody()
                 .jsonPath("$.responseCode").isEqualTo("VALIDATION_ERROR")
                 .jsonPath("$.message").isEqualTo("Some validation failed");
  }

  @Test
  void shouldHandleUseCaseErrors() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    CustomException useCaseException = new CustomException(500, "INTERNAL_ERROR", "Internal processing error");

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.error(useCaseException));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().is5xxServerError()
                 .expectBody()
                 .jsonPath("$.responseCode").isEqualTo("INTERNAL_ERROR")
                 .jsonPath("$.message").isEqualTo("Internal processing error");
  }

  @Test
  void shouldHandleGenericRuntimeExceptions() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    RuntimeException genericException = new RuntimeException("Unexpected error");

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.error(genericException));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().is5xxServerError()
                 .expectBody()
                 .jsonPath("$.responseCode").isEqualTo("INTERNAL_SERVER_ERROR")
                 .jsonPath("$.message").isEqualTo("An unexpected error occurred");
  }

  @Test
  void shouldHandleInvalidJsonRequest() {
    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue("{\"invalid\": \"value\", \"totalAmount\": \"not-a-number\"}")
                 .exchange()
                 .expectStatus().is4xxClientError();
  }

  @Test
  void shouldHandleEmptyRequestBody() {
    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .exchange()
                 .expectStatus().is4xxClientError();
  }

  @Test
  void shouldValidateRouterFunctionConfiguration() {
    DisbursementValidateRequestDTO requestDTO = createValidRequestDTO();
    DisburserUseCase.DisbursementResult successResult = createSuccessResult();

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(successResult));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isOk();

    webTestClient.get()
                 .uri("/disbursements")
                 .exchange()
                 .expectStatus().isNotFound();

    webTestClient.put()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isNotFound();

    webTestClient.delete()
                 .uri("/disbursements")
                 .exchange()
                 .expectStatus().isNotFound();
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

  private DisbursementValidateRequestDTO createInvalidRequestDTO() {
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO();
    requestDTO.setDigitalToken("");
    requestDTO.setNit("");
    requestDTO.setMid("");
    requestDTO.setOriginDateTime("");
    requestDTO.setTotalAmount(new BigDecimal("-100.00"));
    requestDTO.setRecipients(Collections.emptyList());

    return requestDTO;
  }

  private DisburserUseCase.DisbursementResult createSuccessResult() {
    List<DisburserUseCase.RecipientResult> successfulRecipients = Arrays.asList(
        new DisburserUseCase.RecipientResult("txn-1", "001", "key1", new BigDecimal("100.00"), "msg-1"),
        new DisburserUseCase.RecipientResult("txn-2", "002", "key2", new BigDecimal("200.00"), "msg-2")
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
        new DisburserUseCase.RecipientError("txn-2", "002", "@key2", new BigDecimal("200.00"), "ERR001", "Insufficient funds")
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

  @TestConfiguration
  static class TestConfig {
    @Bean
    WebProperties.Resources resources() {
      return new WebProperties.Resources();
    }
  }
}
