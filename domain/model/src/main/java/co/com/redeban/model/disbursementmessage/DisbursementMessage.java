package co.com.redeban.model.disbursementmessage;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementMessage {
  private String reqId;
  private String transactionId;
  private Debtor debtor;
  private Creditor creditor;
}
