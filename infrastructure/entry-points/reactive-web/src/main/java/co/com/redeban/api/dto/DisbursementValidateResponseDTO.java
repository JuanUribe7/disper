package co.com.redeban.api.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class DisbursementValidateResponseDTO {
  private String responseCode;
  private String message;
  private List<Data> data;
  private List<Error> errors;
  private String timestamp;
  private String requestId;

  @NoArgsConstructor
  @AllArgsConstructor
  @Builder(toBuilder = true)
  @Getter
  @Setter
  public static class Data {
    private String serial;
    private String key;
    private BigDecimal amount;
    private String transactionId;
    private String messageId;
  }

  @NoArgsConstructor
  @AllArgsConstructor
  @Builder(toBuilder = true)
  @Getter
  @Setter
  public static class Error {
    private String serial;
    private String key;
    private BigDecimal amount;
    private String transactionId;
    private String errorCode;
    private String errorMessage;
  }
}
