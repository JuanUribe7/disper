package co.com.redeban.api;

import co.com.redeban.api.config.AppProperties;
import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.api.dto.PayoutValidateResponseDTO;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.mapper.PayoutMapper;
import co.com.redeban.api.util.DateTimeUtils;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.usecase.payer.PayerUseCase;
import co.com.redeban.usecase.payer.exception.FatalException;
import co.com.redeban.usecase.payer.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;
import java.util.stream.Collectors;
@Component
@RequiredArgsConstructor
public class Handler {
private final PayerUseCase payerUseCase;
private final RequestValidator requestValidator;
private final AppProperties appProperties;

  public Mono<ServerResponse> validatePayerInfo(ServerRequest serverRequest) {
      String createdAtTime = DateTimeUtils.nowLocalIsoMillis(appProperties.getTimezone());
      String xForwardedFor = serverRequest.headers().firstHeader("X-Forwarded-For");
      String origin= serverRequest.headers().firstHeader("Origin");
    return serverRequest.bodyToMono(PayoutValidateRequestDTO.class)
                        .switchIfEmpty(Mono.error(new FatalException(400, "BAD_REQUEST", "Request body is empty")))
                        .doOnNext(requestValidator::validate)
                        .map(PayoutMapper::toDomain)
                        .doOnNext(domain -> {
                          domain.setXForwardedFor(xForwardedFor);
                          domain.setOrigin(origin);
                          domain.setCreatedAtDateTime(createdAtTime);
                        })
                        .flatMap(payerUseCase::sendDisbursement)
                        .flatMap(result -> {
                          CustomResponses responseType = getCustomResponses(result);

                          List<PayoutValidateResponseDTO.Data> dataList = result.getSuccessfulRecipients().stream()
                                                                                      .map(success -> PayoutValidateResponseDTO.Data.builder()
                                                                                                                                          .serial(success.getSerial())
                                                                                                                                          .key(success.getKey())
                                                                                                                                          .amount(success.getAmount())
                                                                                                                                          .transactionId(success.getTransactionId())
                                                                                                                                          .messageId(success.getMessageId())
                                                                                                                                          .build())
                                                                                      .toList();

                          List<PayoutValidateResponseDTO.Error> errorList =
                              result.getFailedRecipients().isEmpty() ? null :
                              result.getFailedRecipients().stream()
                                    .map(error -> PayoutValidateResponseDTO.Error.builder()
                                                                                                    .serial(error.getSerial())
                                                                                                    .key(error.getKey())
                                                                                                    .amount(error.getAmount())
                                                                                                    .transactionId(error.getTransactionId())
                                                                                                    .errorCode(error.getErrorCode())
                                                                                                    .errorMessage(error.getErrorMessage())
                                                                                                    .build())
                                    .collect(Collectors.toList());

                          PayoutValidateResponseDTO responseDTO = PayoutValidateResponseDTO.builder()
                                                                                                       .responseCode(responseType.getResponseCode())
                                                                                                       .message(responseType.getMessage())
                                                                                                       .data(dataList)
                                                                                                       .errors(errorList)
                                                                                                       .timestamp(LocalDateTime.now(TimeZone.getTimeZone(Constants.TIMEZONE).toZoneId()).toString())
                                                                                                       .requestId(result.getDisbursementId())
                                                                                                       .build();

                          return ServerResponse
                              .status(responseType.getHttpStatus())
                              .contentType(MediaType.APPLICATION_JSON)
                              .bodyValue(responseDTO);
                        });
  }

  private CustomResponses getCustomResponses(PayerUseCase.DisbursementResult result) {
    CustomResponses responseType;
    if (result.getStatus().equals(Constants.STATUS_SUCCESS)) {
      responseType = CustomResponses.DISBURSEMENT_SUCCESS;
    } else if (result.getStatus().equals(Constants.STATUS_PARTIAL)) {
      responseType = CustomResponses.DISBURSEMENT_PARTIAL;
    } else {
      responseType = CustomResponses.DISBURSEMENT_FAILED;
    }
    return responseType;
  }
}
