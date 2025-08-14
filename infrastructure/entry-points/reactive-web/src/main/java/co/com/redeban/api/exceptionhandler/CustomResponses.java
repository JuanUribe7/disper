package co.com.redeban.api.exceptionhandler;

import lombok.Getter;

@Getter
public enum CustomResponses {
  DISBURSEMENT_SENT(202, "DISP-DISBURSER-A202-001", "Disbursement validated and sent successfully"),
  BASIC_VALIDATION_ERROR(400, "DISP-DISBURSER-B400-001", "Basic validation error"),;

  private final Integer httpStatus;
  private final String customStatusCode;
  private final String message;

  CustomResponses(Integer httpStatus, String customStatusCode, String message) {
    this.httpStatus = httpStatus;
    this.customStatusCode = customStatusCode;
    this.message = message;
  }
}
