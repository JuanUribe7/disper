package co.com.redeban.api.mapper;

import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.model.payout.Payout;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PayoutMapper {

  public static Payout toDomain(PayoutValidateRequestDTO payoutValidateRequestDto) {
    return Payout.builder()
                       .digitalToken(payoutValidateRequestDto.getDigitalToken())
                       .nit(payoutValidateRequestDto.getNit())
                       .cu(payoutValidateRequestDto.getCu())
                       .dispersionDateTime(payoutValidateRequestDto.getDispersionDateTime())
                       .sprintNumberOfTransactions(payoutValidateRequestDto.getSprintNumberOfTransactions())
                       .dispersionReference(payoutValidateRequestDto.getDispersionReference())
                       .originDateTime(payoutValidateRequestDto.getOriginDateTime())
                       .totalAmount(payoutValidateRequestDto.getTotalAmount())
                       .recipients(payoutValidateRequestDto.getRecipients().stream()
                                                                 .map(PayoutRecipientMapper::toDomain)
                                                                 .toList())
                       .build();
  }
}
