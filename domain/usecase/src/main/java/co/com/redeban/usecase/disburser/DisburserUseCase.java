package co.com.redeban.usecase.disburser;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursement.gateways.DisbursementRepository;
import co.com.redeban.model.disbursementmessage.Creditor;
import co.com.redeban.model.disbursementmessage.Debtor;
import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.util.ValidationMessages;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.model.validationresult.ValidationResult;
import co.com.redeban.usecase.disburser.exception.*;
import co.com.redeban.usecase.disburser.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class DisburserUseCase {
  private final DisburserRepository disburserRepository;
  private final DisbursementRepository dispersionRepository;
  private final DisbursementMessageSender disbursementMessageSender;
  private final CacheGateway cacheGateway;
  private final Logger logger;

  private static final RecipientError EMPTY_ERROR = new RecipientError(null, null, null, null, null, null);
  private static final RecipientResult EMPTY_RESULT = new RecipientResult(null, null, null, null, null);

  public Mono<DisbursementResult> sendDisbursement(Disbursement disbursement) {
    String disbursementId = UUID.randomUUID().toString();

    logger.info("Processing disbursement {} with digitalToken: {}", disbursementId, disbursement.getDigitalToken());

    disbursement.getRecipients()
                .stream()
                .filter(Objects::nonNull)
                .forEach(recipient -> recipient.setTransactionId(UUID.randomUUID().toString()));

    return findDisburserByDigitalToken(disbursement.getNit(), disbursement.getDigitalToken())
        .switchIfEmpty(Mono.defer(() -> {
          logger.error("Disburser not found with digitalToken: {}", disbursement.getDigitalToken());
          return Mono.error(new DisburserNotFoundException(
              ExceptionResponses.DISBURSER_NOT_FOUND.getHttpStatus(),
              ExceptionResponses.DISBURSER_NOT_FOUND.getResponseCode(),
              ExceptionResponses.DISBURSER_NOT_FOUND.getMessage()));
        }))
        .flatMap(disburser -> {
          if (Boolean.FALSE.equals(disburser.validate())) {
            logger.error("Disburser incoming from DB is invalid or inactive: {}", disburser.toString());
            return Mono.error(new DisburserInvalidException(
                ExceptionResponses.DISBURSER_INVALID.getHttpStatus(),
                ExceptionResponses.DISBURSER_INVALID.getResponseCode(),
                ExceptionResponses.DISBURSER_INVALID.getMessage()));
          }

          return validateDisburserInfo(disbursement, disburser)
              .flatMap(valid -> {
                if (Boolean.TRUE.equals(valid)) {
                    return saveDispersionRecord(disbursement, disburser)
                            .then(processRecipients(disbursement, disburser, disbursementId));
                } else {
                  logger.error("Validation failed for disbursement: {}", disbursementId);
                  return Mono.error(new DisbursementInvalidException(
                      ExceptionResponses.DISBURSEMENT_INVALID.getHttpStatus(),
                      ExceptionResponses.DISBURSEMENT_INVALID.getResponseCode(),
                      ExceptionResponses.DISBURSEMENT_INVALID.getMessage()));
                }
              });
        });
  }
    private Mono<Void> saveDispersionRecord(Disbursement disbursement, Disburser disburser) {
        return dispersionRepository.save(disbursement, disburser);
    }

  private Mono<Tuple2<RecipientResult, RecipientError>> processRecipient(
      DisbursementRecipient recipient, Disburser disburser, String disbursementId,Disbursement disbursement) {

    return validateRecipient(recipient)
        .flatMap(validationResult -> {
          if (validationResult.isValid()) {
            return processValidRecipient(recipient, disburser, disbursementId, disbursement)
                .map(messageId -> {
                  RecipientResult success = new RecipientResult(
                      recipient.getTransactionId(),
                      recipient.getSerial(),
                      recipient.getKey(),
                      recipient.getAmount(),
                      messageId
                  );
                  return Tuples.of(success, EMPTY_ERROR);
                })
                .onErrorResume(error -> {
                  logger.error("Error sending message for recipient {} at disbursement {} with serial {}: {}",
                               recipient.getTransactionId(),
                               disbursementId,
                               recipient.getSerial(),
                               error.getMessage());

                  RecipientError failure = new RecipientError(
                      recipient.getTransactionId(),
                      recipient.getSerial(),
                      recipient.getKey(),
                      recipient.getAmount(),
                      ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getResponseCode(),
                      ExceptionResponses.DISBURSEMENT_MESSAGE_SENDER_FAILED.getMessage()
                  );
                  return Mono.just(Tuples.of(EMPTY_RESULT, failure));
                });
          } else {
            logger.warn("Validation failed for recipient {} at disbursement {} with serial {}",
                        recipient.getTransactionId(),
                        disbursementId,
                        recipient.getSerial());

            String errorCodes = validationResult.getErrors().stream()
                                                .map(ValidationResult.ValidationError::getCode)
                                                .collect(Collectors.joining(", "));

            String errorMessages = validationResult.getErrors().stream()
                                                   .map(ValidationResult.ValidationError::getMessage)
                                                   .collect(Collectors.joining("; "));

            RecipientError failure = new RecipientError(
                recipient.getTransactionId(),
                recipient.getSerial(),
                recipient.getKey(),
                recipient.getAmount(),
                errorCodes,
                errorMessages
            );
            return Mono.just(Tuples.of(EMPTY_RESULT, failure));
          }
        });
  }

  private Mono<DisbursementResult> processRecipients(Disbursement disbursement, Disburser disburser, String disbursementId) {

    List<DisbursementRecipient> recipients = disbursement.getRecipients()
                                                         .stream()
                                                         .filter(Objects::nonNull)
                                                         .toList();

    return Flux.fromIterable(recipients)
               .flatMap(recipient -> processRecipient(recipient, disburser, disbursementId, disbursement))
               .collectList()
               .map(results -> {
                 List<RecipientResult> successfulRecipients = new ArrayList<>();
                 List<RecipientError> failedRecipients = new ArrayList<>();

                 results.forEach(result -> {
                   if (result.getT1() != EMPTY_RESULT) {
                     successfulRecipients.add(result.getT1());
                   }
                   if (result.getT2() != EMPTY_ERROR) {
                     failedRecipients.add(result.getT2());
                   }
                 });

                 String status;
                 if (failedRecipients.isEmpty()) {
                   status = Constants.STATUS_SUCCESS;
                 } else if (successfulRecipients.isEmpty()) {
                   status = Constants.STATUS_FAILED;
                 } else {
                   status = Constants.STATUS_PARTIAL;
                 }
                 return new DisbursementResult(
                     disbursementId,
                     status,
                     successfulRecipients,
                     failedRecipients
                 );
               })
               .doOnSuccess(result -> logger.info("Completed processing all recipients for disbursement: {}", disbursementId));
  }

  private Mono<String> processValidRecipient(DisbursementRecipient recipient, Disburser disburser, String disbursementId, Disbursement disbursement) {

      DisbursementMessage message = DisbursementMessage.builder()
                                                     .requestId(disbursementId)
                                                     .transactionId(recipient.getTransactionId())
                                                     .originDateTime(disbursement.getOriginDateTime())
                                                     .dispersionDateTime(disbursement.getDispersionDateTime())
                                                     .createdAtDateTime(disbursement.getCreatedAtDateTime())
                                                     .dispersionReference(disbursement.getDispersionReference())
                                                     .sprintNumberOfTransactions(disbursement.getSprintNumberOfTransactions())
                                                     .origin(disbursement.getOrigin())
                                                     .xForwardedFor(disbursement.getXForwardedFor())

                                                     .debtor(
                                                         Debtor.builder()
                                                               .name(disburser.getName())
                                                               .nit(disburser.getNit())
                                                               .contact(disburser.getContact())
                                                               .digitalToken(
                                                                   Debtor.DigitalToken.builder()
                                                                                      .cu(disburser.getAccount().getCu())
                                                                                      .fiid(disburser.getAccount().getFiid())
                                                                                      .type(disburser.getAccount().getTypeAccount())
                                                                                      .number(disburser.getAccount().getAccountNumber())
                                                                                      .age(disburser.getAccount().getAgeAccount())
                                                                                      .build()
                                                               )
                                                               .build()
                                                     )
                                                     .creditor(
                                                         Creditor.builder()
                                                                 .serial(recipient.getSerial())
                                                                 .key(recipient.getKey())
                                                                 .amount(recipient.getAmount())
                                                                 .taxRate(recipient.getTaxRate())
                                                                 .build()
                                                     )
                                                     .build();

    return disbursementMessageSender.send(message)
                                    .doOnSuccess(result -> logger.info("Message sent successfully for recipient {} at disbursement {} with serial {}", recipient.getTransactionId(), disbursementId, recipient.getSerial()));
  }

  private Mono<ValidationResult> validateRecipient(DisbursementRecipient recipient) {
    List<ValidationResult.ValidationError> errors = new ArrayList<>();

    if (recipient.getSerial() == null || recipient.getSerial().isBlank()) {
      errors.add(new ValidationResult.ValidationError(ValidationMessages.SERIAL_INVALID.getErrorCode(),
                                                      ValidationMessages.SERIAL_INVALID.getErrorMessage()));
    }

    if (recipient.getKey() == null || recipient.getKey().isBlank()) {
      errors.add(new ValidationResult.ValidationError(ValidationMessages.KEY_INVALID.getErrorCode(),
                                                      ValidationMessages.KEY_INVALID.getErrorMessage()));
    }

    if (recipient.getAmount() == null) {
      errors.add(new ValidationResult.ValidationError(ValidationMessages.AMOUNT_NULL.getErrorCode(),
                                                      ValidationMessages.AMOUNT_NULL.getErrorMessage()));
    } else if (recipient.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
      errors.add(new ValidationResult.ValidationError(ValidationMessages.AMOUNT_NOT_POSITIVE.getErrorCode(),
                                                      ValidationMessages.AMOUNT_NOT_POSITIVE.getErrorMessage()));
    }

    return Mono.just(errors.isEmpty() ?
                     ValidationResult.success() :
                     ValidationResult.failure(errors));
  }

  private Mono<Boolean> validateDisburserInfo(Disbursement disbursement, Disburser disburser) {
    logger.debug("Validating disburser info - disbursement: {}, disburser: {}", disbursement.toString(), disburser.toString());

    BigDecimal recipientsSum = disbursement.getRecipients().stream()
                                           .filter(Objects::nonNull)
                                           .map(DisbursementRecipient::getAmount)
                                           .filter(Objects::nonNull)
                                           .reduce(BigDecimal.ZERO, BigDecimal::add);

    return Mono.just(disbursement.getMid().equals(disburser.getAccount().getCu()) &&
                         disbursement.getTotalAmount().compareTo(recipientsSum) == 0);
  }

  private Mono<Disburser> findDisburserByDigitalToken(String nit, String digitalToken) {
    return Mono.justOrEmpty(cacheGateway.get(digitalToken))
               .switchIfEmpty(
                   Mono.defer(() -> disburserRepository.findByNitAndDigitalToken(nit, digitalToken)
                                                       .onErrorResume(error -> {
                                                         logger.error("Error finding disburser by digitalToken {}: {}", digitalToken, error.getMessage());
                                                         return Mono.error(new FatalException(
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getHttpStatus(),
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getResponseCode(),
                                                             ExceptionResponses.DISBURSER_REPOSITORY_FAILED.getMessage()));
                                                       })
                                                       .doOnNext(disburser -> {
                                                         cacheGateway.put(digitalToken, disburser);
                                                         logger.debug("Disburser with digitalToken {} cached", digitalToken);
                                                       })
                   )
               );
  }

  @Value
  public static class DisbursementResult {
    String disbursementId;
    String status;
    List<RecipientResult> successfulRecipients;
    List<RecipientError> failedRecipients;
  }

  @Value
  public static class RecipientResult {
    String transactionId;
    String serial;
    String key;
    BigDecimal amount;
    String messageId;
  }

  @Value
  public static class RecipientError {
    String transactionId;
    String serial;
    String key;
    BigDecimal amount;
    String errorCode;
    String errorMessage;
  }
}