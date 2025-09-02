package co.com.redeban.model.disbursementmessage;

import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Creditor {
  private String serial;
  private String key;
  private BigDecimal amount;
  private BigDecimal taxRate;
  private String currency;
  private BigDecimal tip;
}
