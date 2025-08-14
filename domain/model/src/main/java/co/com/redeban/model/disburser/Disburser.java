package co.com.redeban.model.disburser;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
@ToString
public class Disburser {
  private String nit;
  private String uniqueCode;
  private String bankAccountNumber;
  private String bankName;
  private String merchantName;
  private String email;
  private String key;
}
