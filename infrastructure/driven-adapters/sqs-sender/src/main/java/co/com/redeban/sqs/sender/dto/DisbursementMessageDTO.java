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
  private String requestId;
  private String transactionId;
  private String originDateTime;
  private String dispersionDateTime;
  private String dispersionReference;
  private String createdAtDateTime;
  private Long sprintNumberOfTransactions;
  private String origin;
  private String xForwardedFor;
  private Debtor debtor;
  private Creditor creditor;
}
