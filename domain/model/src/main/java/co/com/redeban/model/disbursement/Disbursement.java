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
  private String createdAtDateTime;
  private String dispersionDateTime;
  private String dispersionReference;
  private Long sprintNumberOfTransactions;
  private String xForwardedFor;
  private String origin;
  private BigDecimal totalAmount;
  private List<DisbursementRecipient> recipients;

  @Override
  public String toString() {
    return "Disbursement{" +
            "digitalToken='" + maskString(digitalToken, 18) + '\'' +
            ", mid='" + maskString(mid) + '\'' +
            ", nit='" + nit + '\'' +
            ", originDateTime='" + originDateTime + '\'' +
            ", dispersionDateTime='" + dispersionDateTime + '\'' +
            ", dispersionReference='" + dispersionReference + '\'' +
            ", sprintNumberOfTransactions='" + sprintNumberOfTransactions + '\'' +
            ", totalAmount=" + maskString(totalAmount != null ? totalAmount.toString() : null) +
            ", X-Forwarded-For='" + maskString(xForwardedFor) + '\'' +
            ", Origin='" + maskString(origin) + '\'' +
            ", recipients=" + (recipients != null ?
            recipients.stream()
                    .map(recipient -> recipient != null ? recipient.toString() : "null")
                    .toList() : "null") +
            '}';
  }


}
