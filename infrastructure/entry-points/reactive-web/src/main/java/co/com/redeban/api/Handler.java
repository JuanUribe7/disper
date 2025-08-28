package co.com.redeban.api;

import co.com.redeban.api.config.AppProperties;
import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateResponseDTO;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.mapper.DisbursementMapper;
import co.com.redeban.api.util.DateTimeUtils;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import co.com.redeban.usecase.disburser.exception.FatalException;
import co.com.redeban.usecase.disburser.util.Constants;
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
private final DisburserUseCase disburserUseCase;
private final RequestValidator requestValidator;
private final AppProperties appProperties;

  public Mono<ServerResponse> validateDisburserInfo(ServerRequest serverRequest) {
      String createdAtTime = DateTimeUtils.nowLocalIsoMillis(appProperties.getTimezone());
      String xForwardedFor = serverRequest.headers().firstHeader("X-Forwarded-For");
      String origin= serverRequest.headers().firstHeader("Origin");
    return serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)
                        .switchIfEmpty(Mono.error(new FatalException(400, "BAD_REQUEST", "Request body is empty")))
                        .doOnNext(requestValidator::validate)
                        .map(DisbursementMapper::toDomain)
                        .doOnNext(domain -> {
                          domain.setXForwardedFor(xForwardedFor);
                          domain.setOrigin(origin);
                          domain.setCreatedAtDateTime(createdAtTime);
                        })
                        .flatMap(disburserUseCase::sendDisbursement)
                        .flatMap(result -> {
                          CustomResponses responseType = getCustomResponses(result);

                          List<DisbursementValidateResponseDTO.Data> dataList = result.getSuccessfulRecipients().stream()
                                                                                      .map(success -> DisbursementValidateResponseDTO.Data.builder()
                                                                                                                                          .serial(success.getSerial())
                                                                                                                                          .key(success.getKey())
                                                                                                                                          .amount(success.getAmount())
                                                                                                                                          .transactionId(success.getTransactionId())
                                                                                                                                          .messageId(success.getMessageId())
                                                                                                                                          .build())
                                                                                      .toList();

                          List<DisbursementValidateResponseDTO.Error> errorList =
                              result.getFailedRecipients().isEmpty() ? null :
                              result.getFailedRecipients().stream()
                                    .map(error -> DisbursementValidateResponseDTO.Error.builder()
                                                                                                    .serial(error.getSerial())
                                                                                                    .key(error.getKey())
                                                                                                    .amount(error.getAmount())
                                                                                                    .transactionId(error.getTransactionId())
                                                                                                    .errorCode(error.getErrorCode())
                                                                                                    .errorMessage(error.getErrorMessage())
                                                                                                    .build())
                                    .collect(Collectors.toList());

                          DisbursementValidateResponseDTO responseDTO = DisbursementValidateResponseDTO.builder()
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

  private CustomResponses getCustomResponses(DisburserUseCase.DisbursementResult result) {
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
