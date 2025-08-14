package co.com.redeban.model.disbursement;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
@ToString
public class Disbursement {
  private String key;
  private String sourceAccount;
  private String destinationAccount;
  private BigDecimal amount;
}
