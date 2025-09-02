package co.com.redeban.model.disbursementmessage;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class PayoutMessage {
  private String requestId;
  private String transactionId;
  private String nit;
  private String originDateTime;
  private String dispersionDateTime;
  private String dispersionReference;
  private String createdAtDateTime;
  private Debtor debtor;
  private Creditor creditor;
}
