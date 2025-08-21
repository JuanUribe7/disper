package co.com.redeban.sqs.sender.dto;

import co.com.redeban.model.disbursementmessage.Creditor;
import co.com.redeban.model.disbursementmessage.Debtor;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementMessageDTO {
  private String reqId;
  private String transactionId;
  private Debtor debtor;
  private Creditor creditor;
}
