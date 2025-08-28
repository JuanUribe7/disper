package co.com.redeban.sqs.sender.mapper;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.sqs.sender.dto.DisbursementMessageDTO;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementMessageMapper {
  public static DisbursementMessageDTO toDisbursementMessageDTO(DisbursementMessage message) {
    return DisbursementMessageDTO.builder()
                                 .requestId(message.getRequestId())
                                 .transactionId(message.getTransactionId())
                                 .createdAtDateTime(message.getCreatedAtDateTime())
                                 .originDateTime(message.getOriginDateTime())
                                 .dispersionDateTime(message.getDispersionDateTime())
                                 .dispersionReference(message.getDispersionReference())
                                 .sprintNumberOfTransactions(message.getSprintNumberOfTransactions())
                                 .xForwardedFor(String.valueOf(message.getXForwardedFor()))
                                 .origin(String.valueOf(message.getOrigin()))
                                 .debtor(message.getDebtor())
                                 .creditor(message.getCreditor())
                                 .build();
  }
}
