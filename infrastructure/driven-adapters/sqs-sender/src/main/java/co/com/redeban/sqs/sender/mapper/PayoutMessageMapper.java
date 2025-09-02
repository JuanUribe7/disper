package co.com.redeban.sqs.sender.mapper;

import co.com.redeban.model.disbursementmessage.PayoutMessage;
import co.com.redeban.sqs.sender.dto.PayoutMessageDTO;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PayoutMessageMapper {
  public static PayoutMessageDTO toDisbursementMessageDTO(PayoutMessage message) {
    return PayoutMessageDTO.builder()
                                 .requestId(message.getRequestId())
                                 .transactionId(message.getTransactionId())
                                 .createdAtDateTime(message.getCreatedAtDateTime())
                                 .originDateTime(message.getOriginDateTime())
                                 .dispersionDateTime(message.getDispersionDateTime())
                                 .dispersionReference(message.getDispersionReference())
                                 .debtor(message.getDebtor())
                                 .creditor(message.getCreditor())
                                 .build();
  }
}
