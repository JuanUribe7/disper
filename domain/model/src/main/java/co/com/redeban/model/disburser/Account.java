package co.com.redeban.model.disburser;

import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Account implements SensitiveMasking {
  private String cu;
  private String fiid;
  private String typeAccount;
  private String accountNumber;
  private String ageAccount;

  @Override
  public String toString() {
    return "Account{" +
        "cu='" + maskString(cu) + '\'' +
        ", fiid='" + maskString(fiid) + '\'' +
        ", typeAccount='" + typeAccount + '\'' +
        ", accountNumber='" + maskString(accountNumber, 6) + '\'' +
        ", ageAccount='" + maskString(ageAccount) + '\'' +
        '}';
  }

  public Boolean validate() {
    return (this.cu != null && !this.cu.isEmpty()) &&
        (this.fiid != null && !this.fiid.isEmpty()) &&
        (this.typeAccount != null && !this.typeAccount.isEmpty()) &&
        (this.accountNumber != null && !this.accountNumber.isEmpty()) &&
        (this.ageAccount != null && !this.ageAccount.isEmpty());
  }
}
