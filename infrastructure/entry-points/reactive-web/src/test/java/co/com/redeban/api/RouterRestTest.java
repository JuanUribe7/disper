package co.com.redeban.api;

import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateResponseDTO;
import co.com.redeban.api.exceptionhandler.CustomAttributes;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.exceptionhandler.GlobalExceptionHandler;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.CustomException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
  void shouldReturnSuccessfulResponseWhenDisbursementRequestIsValid() {
    String messageId = "MSG-123456";
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("100.00"));

    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenReturn(Mono.just(messageId));

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().isEqualTo(CustomResponses.DISBURSEMENT_SENT.getHttpStatus())
                 .expectBody(DisbursementValidateResponseDTO.class)
                 .value(response -> {
                   assert response.getCustomStatusCode().equals(CustomResponses.DISBURSEMENT_SENT.getCustomStatusCode());
                   assert response.getMessage().equals(CustomResponses.DISBURSEMENT_SENT.getMessage());
                   assert response.getData().getMessageId().equals(messageId);
                 });
  }

  @Test
  void shouldHandleValidationErrors() {
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("-100.00"));

    CustomException validationException = new CustomException(400, "Test Error Code", "Some validation failed");
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenThrow(validationException);

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().is4xxClientError();
  }

  @Test
  void shouldHandleOtherErrors() {
    DisbursementValidateRequestDTO requestDTO = new DisbursementValidateRequestDTO("test-key",
                                                                                   "sourceAccount123",
                                                                                   "destinationAccount456",
                                                                                   new BigDecimal("100.00"));

    RuntimeException exception = new RuntimeException("Unexpected error");
    when(requestValidator.validate(any(DisbursementValidateRequestDTO.class))).thenReturn(requestDTO);
    when(disburserUseCase.sendDisbursement(any(Disbursement.class))).thenThrow(exception);

    webTestClient.post()
                 .uri("/disbursements")
                 .contentType(MediaType.APPLICATION_JSON)
                 .bodyValue(requestDTO)
                 .exchange()
                 .expectStatus().is5xxServerError();
  }

  @TestConfiguration
  static class TestConfig {
    @Bean
    WebProperties.Resources resources() {
      return new WebProperties.Resources();
    }
  }
}
