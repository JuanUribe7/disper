package co.com.redeban.usecase.payer;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payer.gateways.PayerRepository;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.model.payout.gateways.PayoutRepository;
import co.com.redeban.model.disbursementmessage.Creditor;
import co.com.redeban.model.disbursementmessage.Debtor;
import co.com.redeban.model.disbursementmessage.PayoutMessage;
import co.com.redeban.model.disbursementmessage.gateways.PayoutMessageSender;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.transaction.gateways.TransactionRepository;
import co.com.redeban.model.util.ValidationMessages;
import co.com.redeban.usecase.payer.exception.*;
import co.com.redeban.usecase.payer.exception.ExceptionResponses;
import co.com.redeban.usecase.payer.log.LogMessages;
import co.com.redeban.usecase.payer.constants.ValidationConstants;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.model.validationresult.ValidationResult;
import co.com.redeban.usecase.payer.util.Constants;
import co.com.redeban.usecase.payer.util.PayoutIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;
import co.com.redeban.usecase.payer.exception.FatalException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class PayerUseCase {
  private final PayerRepository payerRepository;
  private final PayoutRepository payoutRepository;
  private final PayoutMessageSender payoutMessageSender;
  private final TransactionRepository transactionRepository;
  private final CacheGateway cacheGateway;
  private final Logger logger;

  private static final RecipientError EMPTY_ERROR = new RecipientError(null, null, null, null, null, null);
  private static final RecipientResult EMPTY_RESULT = new RecipientResult(null, null, null, null, null);

  public Mono<DisbursementResult> sendDisbursement(Payout payout) {
    // ID determinístico basado en contenido del payout
    String disbursementId = PayoutIdGenerator.generateDeterministicDisbursementId(payout);

    logger.info(LogMessages.DISBURSEMENT_PROCESSING_STARTED.getTemplate(), disbursementId, payout.getDigitalToken());

    // Generar transactionIds determinísticos basados en los datos del recipient
    PayoutIdGenerator.generateAndSetTransactionIds(payout);

    return findPayerByDigitalToken(payout.getNit(), payout.getDigitalToken())
        .switchIfEmpty(Mono.defer(() -> {
          logger.error(LogMessages.PAYER_NOT_FOUND.getTemplate(), payout.getDigitalToken());
          return Mono.error(new PayerNotFoundException(
              ExceptionResponses.PAYER_NOT_FOUND.getHttpStatus(),
              ExceptionResponses.PAYER_NOT_FOUND.getResponseCode(),
              ExceptionResponses.PAYER_NOT_FOUND.getMessage()));
        }))
        .flatMap(payer -> {
          if (Boolean.FALSE.equals(payer.validate())) {
            logger.error(LogMessages.PAYER_INVALID_FROM_DB.getTemplate(), payer.toString());
            return Mono.error(new PayerInvalidException(
                ExceptionResponses.PAYER_INVALID.getHttpStatus(),
                ExceptionResponses.PAYER_INVALID.getResponseCode(),
                ExceptionResponses.PAYER_INVALID.getMessage()));
          }

          return validatePayerInfo(payout, payer)
              .flatMap(validationResult -> {
                  if (validationResult.isValid()) {
                      return saveDispersionRecord(payout, payer, disbursementId)
                              .then(processRecipients(payout, payer, disbursementId));
                  } else {
                      String errorCodes = validationResult.getErrors().stream()
                              .map(ValidationResult.ValidationError::getCode)
                              .collect(Collectors.joining(", "));

                      String errorMessages = validationResult.getErrors().stream()
                              .map(ValidationResult.ValidationError::getMessage)
                              .collect(Collectors.joining("; "));

                      logger.error(LogMessages.DISBURSEMENT_VALIDATION_FAILED.getTemplate(),
                              disbursementId, errorCodes, errorMessages);

                      return Mono.error(new PayoutInvalidException(
                              ExceptionResponses.DISBURSEMENT_INVALID.getHttpStatus(),
                              errorCodes,
                              errorMessages));
                  }
              });
        });
  }
    private Mono<Void> saveDispersionRecord(Payout payout, Payer payer, String disbursementId) {
        return payoutRepository.save(payout, payer, disbursementId);
    }

  private Mono<Tuple2<RecipientResult, RecipientError>> processRecipient(
          DisbursementRecipient recipient, Payer payer, String disbursementId, Payout payout) {

    return validateRecipient(recipient)
        .flatMap(validationResult -> {
          if (validationResult.isValid()) {
            return processValidRecipient(recipient, payer, disbursementId, payout)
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
                  logger.error(LogMessages.RECIPIENT_MESSAGE_SEND_ERROR.getTemplate(),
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
            logger.warn(LogMessages.VALIDATION_RECIPIENT_FAILED.getTemplate(),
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

  private Mono<DisbursementResult> processRecipients(Payout payout, Payer payer, String disbursementId) {
    if (payout.getRecipients() == null) {
      throw new NullPointerException("Recipients list cannot be null");
    }

    List<DisbursementRecipient> recipients = payout.getRecipients()
                                                         .stream()
                                                         .filter(Objects::nonNull)
                                                         .toList();

    return Flux.fromIterable(recipients)
               .flatMap(recipient -> processRecipient(recipient, payer, disbursementId, payout), 50)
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
               .doOnSuccess(result -> logger.info(LogMessages.DISBURSEMENT_PROCESSING_COMPLETED.getTemplate(), disbursementId));
  }

  private Mono<String> processValidRecipient(DisbursementRecipient recipient, Payer payer, String disbursementId, Payout payout) {

      PayoutMessage message = PayoutMessage.builder()
                                                     .requestId(disbursementId)
                                                     .transactionId(recipient.getTransactionId())
                                                     .nit(payout.getNit())
                                                     .originDateTime(payout.getOriginDateTime())
                                                     .dispersionDateTime(payout.getDispersionDateTime())
                                                     .createdAtDateTime(payout.getCreatedAtDateTime())
                                                     .dispersionReference(payout.getDispersionReference())
                                                     .debtor(
                                                         Debtor.builder()
                                                               .name(payer.getName())
                                                               .nit(payer.getNit())
                                                               .contact(payer.getContact())
                                                               .digitalToken(
                                                                   Debtor.DigitalToken.builder()
                                                                                      .cu(payer.getAccount().getCu())
                                                                                      .fiid(payer.getAccount().getFiid())
                                                                                      .type(payer.getAccount().getTypeAccount())
                                                                                      .number(payer.getAccount().getAccountNumber())
                                                                                      .age(payer.getAccount().getAgeAccount())
                                                                                      .build()
                                                               )
                                                               .build()
                                                     )
                                                     .creditor(
                                                         Creditor.builder()
                                                                 .serial(recipient.getSerial())
                                                                 .key(recipient.getKey())
                                                                 .currency(recipient.getCurrency())
                                                                 .amount(recipient.getAmount())
                                                                 .taxRate(recipient.getTaxRate())
                                                                 .tip(recipient.getTip())
                                                                 .build()
                                                     )
                                                     .build();

    return transactionRepository.save(message)
                                .doOnSuccess(result -> logger.debug(LogMessages.TRANSACTION_SAVED_SUCCESS.getTemplate(), recipient.getTransactionId()))
                                .then(payoutMessageSender.send(message))
                                .doOnSuccess(result -> logger.info(LogMessages.RECIPIENT_MESSAGE_SENT_SUCCESS.getTemplate(), recipient.getTransactionId(), disbursementId, recipient.getSerial()))
                                .cast(String.class);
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

  private Mono<ValidationResult> validatePayerInfo(Payout payout, Payer payer) {
    logger.debug(LogMessages.PAYER_VALIDATION_STARTED.getTemplate(), payout.getDigitalToken());
    List<ValidationResult.ValidationError> errors = new ArrayList<>();

    BigDecimal recipientsSum = payout.getRecipients().stream()
            .filter(Objects::nonNull)
            .map(DisbursementRecipient::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    logger.debug(LogMessages.VALIDATION_CU_MISMATCH.getTemplate(), payout.getCu(), payer.getAccount().getCu());
    boolean cuMatches = payout.getCu().equals(payer.getAccount().getCu());
    if (!cuMatches) {
        errors.add(new ValidationResult.ValidationError(
                ValidationConstants.ERR_CU_MISMATCH,
                ValidationConstants.MSG_CU_MISMATCH
        ));
    }

    logger.debug(LogMessages.VALIDATION_AMOUNT_MISMATCH.getTemplate(), payout.getTotalAmount(), recipientsSum);
    boolean totalAmountMatches = payout.getTotalAmount().compareTo(recipientsSum) == 0;
    if (!totalAmountMatches) {
        errors.add(new ValidationResult.ValidationError(
                ValidationConstants.ERR_TOTAL_AMOUNT_MISMATCH,
                ValidationConstants.MSG_TOTAL_AMOUNT_MISMATCH
        ));
    }

    return Mono.just(errors.isEmpty() ?
            ValidationResult.success() :
            ValidationResult.failure(errors));
  }

  private Mono<Payer> findPayerByDigitalToken(String nit, String digitalToken) {
    return Mono.justOrEmpty(cacheGateway.get(digitalToken))
               .switchIfEmpty(
                   Mono.defer(() -> payerRepository.findByNitAndDigitalToken(nit, digitalToken)
                                                       .onErrorResume(error -> {
                                                         logger.error(LogMessages.PAYER_REPOSITORY_ERROR.getTemplate(), digitalToken, error.getMessage());
                                                         return Mono.error(new FatalException(
                                                             ExceptionResponses.PAYER_REPOSITORY_FAILED.getHttpStatus(),
                                                             ExceptionResponses.PAYER_REPOSITORY_FAILED.getResponseCode(),
                                                             ExceptionResponses.PAYER_REPOSITORY_FAILED.getMessage()));
                                                       })
                                                       .doOnNext(payer -> {
                                                         cacheGateway.put(digitalToken, payer);
                                                         logger.debug(LogMessages.PAYER_CACHED.getTemplate(), digitalToken);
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