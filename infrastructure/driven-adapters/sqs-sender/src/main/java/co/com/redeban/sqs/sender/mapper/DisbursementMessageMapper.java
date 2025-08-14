package co.com.redeban.sqs.sender.mapper;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.sqs.sender.dto.DisbursementMessageDTO;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementMessageMapper {
  public static DisbursementMessageDTO toDisbursementMessageDTO(DisbursementMessage message) {
    return DisbursementMessageDTO.builder()
        .uniqueCode(message.getUniqueCode())
        .sourceAccount(message.getSourceAccount())
        .destinationAccount(message.getDestinationAccount())
        .amount(message.getAmount())
        .key(message.getKey())
        .build();
  }
}
