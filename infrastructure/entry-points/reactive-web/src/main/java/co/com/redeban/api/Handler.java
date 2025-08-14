package co.com.redeban.api;

import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.api.dto.DisbursementValidateResponseDTO;
import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.api.mapper.DisbursementMapper;
import co.com.redeban.api.validation.RequestValidator;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class Handler {
private final DisburserUseCase disburserUseCase;
private final RequestValidator requestValidator;

  public Mono<ServerResponse> validateDisburserInfo(ServerRequest serverRequest) {
    return serverRequest.bodyToMono(DisbursementValidateRequestDTO.class)
                        .doOnNext(requestValidator::validate)
                        .map(DisbursementMapper::toDomain)
                        .flatMap(disburserUseCase::sendDisbursement)
                        .flatMap(messageId -> ServerResponse.status(CustomResponses.DISBURSEMENT_SENT.getHttpStatus())
                                                            .contentType(MediaType.APPLICATION_JSON)
                                                            .bodyValue(DisbursementValidateResponseDTO.builder()
                                                                                                      .customStatusCode(CustomResponses.DISBURSEMENT_SENT.getCustomStatusCode())
                                                                                                      .message(CustomResponses.DISBURSEMENT_SENT.getMessage())
                                                                                                      .data(new DisbursementValidateResponseDTO.Data(messageId))
                                                                                                      .build()));
  }
}
