package co.com.redeban.model.disburser;

import co.com.redeban.model.util.SensitiveMasking;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Contact implements SensitiveMasking {
  private String address;
  private String postalCode;
  private String daneCode;
  private String townName;
  private String country;
  private String mobileNumber;
  private String email;

  @Override
  public String toString() {
    return "Contact{" +
        "address='" + maskString(address, 10) + '\'' +
        ", postalCode='" + maskString(postalCode) + '\'' +
        ", daneCode='" + maskString(daneCode) + '\'' +
        ", townName='" + maskString(townName) + '\'' +
        ", country='" + country + '\'' +
        ", mobileNumber='" + maskString(mobileNumber) + '\'' +
        ", email='" + maskString(email, 6) + '\'' +
        '}';
  }

  public Boolean validate() {
    return (this.address != null && !this.address.isEmpty()) &&
        (this.postalCode != null && !this.postalCode.isEmpty()) &&
        (this.daneCode != null && !this.daneCode.isEmpty()) &&
        (this.townName != null && !this.townName.isEmpty()) &&
        (this.country != null && !this.country.isEmpty()) &&
        (this.mobileNumber != null && !this.mobileNumber.isEmpty()) &&
        (this.email != null && !this.email.isEmpty());
  }
}
