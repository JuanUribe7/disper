package co.com.redeban.sqs.sender.dto;

import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementMessageDTO {
  private String uniqueCode;
  private String sourceAccount;
  private String destinationAccount;
  private BigDecimal amount;
  private String key;
}
