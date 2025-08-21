package co.com.redeban.model.disbursement;
import co.com.redeban.model.disbursementrecipient.DisbursementRecipient;
import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Disbursement implements SensitiveMasking {
  private String digitalToken;
  private String nit;
  private String mid;
  private String originDateTime;
  private BigDecimal totalAmount;
  private List<DisbursementRecipient> recipients;

  @Override
  public String toString() {
    return "Disbursement{" +
        "digitalToken='" + maskString(digitalToken, 18) + '\'' +
        ", mid='" + maskString(mid) + '\'' +
        ", nit='" + nit + '\'' +
        ", originDateTime='" + originDateTime + '\'' +
        ", totalAmount=" + maskString(totalAmount != null ? totalAmount.toString() : null) +
        ", recipients=" + (recipients != null ?
                           recipients.stream()
                                     .map(recipient -> recipient != null ? recipient.toString() : "null")
                                     .toList() : "null") +
        '}';
  }
}
