package co.com.redeban.sqs.sender.mapper;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.sqs.sender.dto.DisbursementMessageDTO;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementMessageMapper {
  public static DisbursementMessageDTO toDisbursementMessageDTO(DisbursementMessage message) {
    return DisbursementMessageDTO.builder()
                                 .reqId(message.getReqId())
                                 .transactionId(message.getTransactionId())
                                 .debtor(message.getDebtor())
                                 .creditor(message.getCreditor())
                                 .build();
  }
}
