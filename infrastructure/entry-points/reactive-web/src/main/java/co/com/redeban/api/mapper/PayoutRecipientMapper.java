package co.com.redeban.api.mapper;

import co.com.redeban.api.dto.PayoutRecipientRequestDTO;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PayoutRecipientMapper {

  public static DisbursementRecipient toDomain(PayoutRecipientRequestDTO payoutRecipientRequestDto) {
    return DisbursementRecipient.builder()
            .serial(payoutRecipientRequestDto.getSerial())
            .key(payoutRecipientRequestDto.getKey())
            .currency(payoutRecipientRequestDto.getCurrency())
            .amount(payoutRecipientRequestDto.getAmount())
            .taxRate(payoutRecipientRequestDto.getTaxRate())
            .tip(payoutRecipientRequestDto.getTip())
            .build();
  }
}
