package co.com.redeban.model.disbursementmessage;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
@ToString
public class DisbursementMessage {
  private String uniqueCode;
  private String sourceAccount;
  private String destinationAccount;
  private BigDecimal amount;
  private String key;
}
