package co.com.redeban.usecase.disburser.exception;

import lombok.Getter;

@Getter
public enum ExceptionResponses {
  DISBURSER_REPOSITORY_FAILED(500, "DISP-DISBURSER-I500-001", "Failed to retrieve disburser from repository"),
  DISBURSER_NOT_FOUND(404, "DISP-DISBURSER-B404-001", "Disburser not found with the provided key"),
  DISBURSEMENT_INVALID(400, "DISP-DISBURSER-B400-002", "The key validation failed"),
  DISBURSEMENT_MESSAGE_SENDER_FAILED(500, "DISP-DISBURSER-I500-002", "Failed to send disbursement message");

  private final Integer httpStatus;
  private final String customStatusCode;
  private final String message;

  ExceptionResponses(Integer httpStatus, String customStatusCode, String message) {
    this.httpStatus = httpStatus;
    this.customStatusCode = customStatusCode;
    this.message = message;
  }
}
