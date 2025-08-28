package co.com.redeban.model.disbursementmessage;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementMessage {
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
