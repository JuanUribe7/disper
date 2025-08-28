package co.com.redeban.model.disbursementrecipient;
import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementRecipient implements SensitiveMasking {
  private String serial;
  private String key;
  private String currency;
  private BigDecimal amount;
  private BigDecimal taxRate;
  private BigDecimal tip;
  private String transactionId;

  @Override
  public String toString() {
    return "DisbursementRecipient{" +
            "serial='" + serial + '\'' +
            ", key='" + maskString(key) + '\'' +
            ", currency='" + maskString(currency) + '\'' +
            ", amount=" + maskString(amount != null ? amount.toString() : null) +
            ", taxRate=" + maskString(taxRate != null ? taxRate.toString() : null) +
            ", tip='" + maskString(tip != null ? taxRate.toString() : null) + '\'' +
            ", txId='" + maskString(transactionId) + '\'' +
            '}';
  }
}
