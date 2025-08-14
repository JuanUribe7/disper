package co.com.redeban.usecase.disburser;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.usecase.disburser.exception.*;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class DisburserUseCase {
  private final DisburserRepository disburserRepository;
  private final DisbursementMessageSender disbursementMessageSender;
  private final CacheGateway cacheGateway;
  private final Logger logger;

  public Mono<String> sendDisbursement(Disbursement disbursement) {
    logger.info("Processing disbursement with key: {}", disbursement.getKey());

    return findDisburserByKey(disbursement.getKey())
            .switchIfEmpty(Mono.defer(() -> {
              logger.error("Disburser not found for key: {}", disbursement.getKey());
              return Mono.error(new DisburserNotFoundException(
                                        ExceptionResponses.DISBURSER_NOT_FOUND.getHttpStatus(),
                                        ExceptionResponses.DISBURSER_NOT_FOUND.getCustomStatusCode(),
                                        ExceptionResponses.DISBURSER_NOT_FOUND.getMessage()));
            }))
            .flatMap(disburser -> validateDisburserInfo(disbursement, disburser)
                .flatMap(valid -> {
                  if (Boolean.TRUE.equals(valid)) {
                    return disbursementMessageSender.send(
                                                        DisbursementMessage.builder()
                                                            .uniqueCode(disburser.getUniqueCode())
                                                            .sourceAccount(disbursement.getSourceAccount())
                                                            .destinationAccount(disbursement.getDestinationAccount())
                                                            .amount(disbursement.getAmount())
                                                            .key(disbursement.getKey())
                                                            .build())
                                                    .doOnSuccess(result -> logger.info("Disbursement message sent successfully"))
                                                    .onErrorMap(error -> {
                                                      logger.error("Error sending disbursement message: {}", error.getMessage());
                                                      return new FatalException(
                                                          ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getHttpStatus(),
                                                          ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getCustomStatusCode(),
                                                          ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getMessage());
                                                    });
                  } else {
                    logger.error("Validation failed for disbursement with key: {}", disbursement.getKey());
                    return Mono.error(new DisbursementInvalidException(
                        ExceptionResponses.DISBURSEMENT_INVALID.getHttpStatus(),
                        ExceptionResponses.DISBURSEMENT_INVALID.getCustomStatusCode(),
                        ExceptionResponses.DISBURSEMENT_INVALID.getMessage()));
                  }
                }));
  }

  private Mono<Boolean> validateDisburserInfo(Disbursement disbursement, Disburser disburser) {
    logger.debug("Validating disburser info - disbursement: {}, disburser: {}", disbursement.toString(), disburser.toString());
    return Mono.just(disburser.getBankAccountNumber().equals(disbursement.getSourceAccount()) &&
                    disburser.getKey().equals(disbursement.getKey()));
  }

  private Mono<Disburser> findDisburserByKey(String key) {
    return Mono.justOrEmpty(cacheGateway.get(key))
               .switchIfEmpty(
                   Mono.defer(() -> disburserRepository.findByKey(key)
                                                       .onErrorResume(error -> {
                                                         logger.error("Error finding disburser by key {}: {}", key, error.getMessage());
                                                         return Mono.error(new FatalException(
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getHttpStatus(),
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getCustomStatusCode(),
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getMessage()));
                                                       })
                                                       .doOnNext(disburser -> {
                                                         cacheGateway.put(key, disburser);
                                                         logger.debug("Disburser with key {} cached", key);
                                                       })
                   )
               );
  }
}
