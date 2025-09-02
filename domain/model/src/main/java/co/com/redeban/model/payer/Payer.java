package co.com.redeban.model.payer;
import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Payer implements SensitiveMasking {
  private String name;
  private String nit;
  private String digitalToken;
  private co.com.redeban.model.payer.Contact contact;
  private co.com.redeban.model.payer.Account account;
  private Boolean isActive;

  @Override
  public String toString() {
    return "Payer{" +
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
