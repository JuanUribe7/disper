package co.com.redeban.api.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementValidateResponseDTO {
  private String customStatusCode;
  private String message;
  private Data data;

  @NoArgsConstructor
  @AllArgsConstructor
  @Getter
  @Setter
  public static class Data {
    private String messageId;
  }
}
