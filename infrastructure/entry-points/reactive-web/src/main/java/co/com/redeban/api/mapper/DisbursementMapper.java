package co.com.redeban.api.mapper;

import co.com.redeban.api.dto.DisbursementValidateRequestDTO;
import co.com.redeban.model.disbursement.Disbursement;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DisbursementMapper {

  public static Disbursement toDomain(DisbursementValidateRequestDTO disbursementValidateRequestDto) {
    return Disbursement.builder()
                       .digitalToken(disbursementValidateRequestDto.getDigitalToken())
                       .nit(disbursementValidateRequestDto.getNit())
                       .mid(disbursementValidateRequestDto.getMid())
                       .dispersionDateTime(disbursementValidateRequestDto.getDispersionDateTime())
                       .sprintNumberOfTransactions(disbursementValidateRequestDto.getSprintNumberOfTransactions())
                       .dispersionReference(disbursementValidateRequestDto.getDispersionReference())
                       .originDateTime(disbursementValidateRequestDto.getOriginDateTime())
                       .totalAmount(disbursementValidateRequestDto.getTotalAmount())
                       .recipients(disbursementValidateRequestDto.getRecipients().stream()
                                                                 .map(DisbursementRecipientMapper::toDomain)
                                                                 .toList())
                       .build();
  }
}
