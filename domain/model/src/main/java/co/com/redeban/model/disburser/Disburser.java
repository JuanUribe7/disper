package co.com.redeban.model.disburser;
import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Disburser implements SensitiveMasking {
  private String name;
  private String nit;
  private String digitalToken;
  private Contact contact;
  private Account account;
  private Boolean isActive;

  @Override
  public String toString() {
    return "Disburser{" +
        "name='" + name + '\'' +
        ", nit='" + maskString(nit) + '\'' +
        ", digitalToken='" + maskString(digitalToken, 18) + '\'' +
        ", contact=" + (contact != null ? contact.toString() : "null") +
        ", account=" + (account != null ? account.toString() : "null") +
        ", isActive=" + isActive +
        '}';
  }

  public Boolean validate() {
    return (this.name != null && !this.name.isEmpty()) &&
        (this.nit != null && !this.nit.isEmpty()) &&
        (this.digitalToken != null && !this.digitalToken.isEmpty()) &&
        (this.contact != null && this.contact.validate()) &&
        (this.account != null && this.account.validate()) &&
        (this.isActive != null) && this.isActive;
  }
}
