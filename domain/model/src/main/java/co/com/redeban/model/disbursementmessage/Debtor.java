package co.com.redeban.model.disbursementmessage;

import co.com.redeban.model.disburser.Contact;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Debtor {
  private String name;
  private String nit;
  private Contact contact;
  private DigitalToken digitalToken;

  @NoArgsConstructor
  @AllArgsConstructor
  @Builder(toBuilder = true)
  @Getter
  @Setter
  public static class DigitalToken {
    private String cu;
    private String fiid;
    private String type;
    private String number;
    private String age;
  }
}
