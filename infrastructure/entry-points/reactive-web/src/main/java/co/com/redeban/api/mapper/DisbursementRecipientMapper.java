package co.com.redeban.api.mapper;

import co.com.redeban.api.dto.DisbursementRecipientRequestDTO;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementRecipientMapper {

  public static DisbursementRecipient toDomain(DisbursementRecipientRequestDTO disbursementRecipientRequestDto) {
    return DisbursementRecipient.builder()
                                .serial(disbursementRecipientRequestDto.getSerial())
                                .key(disbursementRecipientRequestDto.getKey())
                                .amount(disbursementRecipientRequestDto.getAmount())
                                .taxRate(disbursementRecipientRequestDto.getTaxRate())
                                .build();
  }
}
