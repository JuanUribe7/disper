package co.com.redeban.api.mapper;

import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.model.disbursement.Disbursement;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementMapper {

  public static Disbursement toDomain(DisbursementValidateRequestDTO disbursementValidateRequestDto) {
    return Disbursement.builder()
                       .key(disbursementValidateRequestDto.getKey())
                       .sourceAccount(disbursementValidateRequestDto.getSourceAccount())
                       .destinationAccount(disbursementValidateRequestDto.getDestinationAccount())
                       .amount(disbursementValidateRequestDto.getAmount())
                       .build();
  }
}
