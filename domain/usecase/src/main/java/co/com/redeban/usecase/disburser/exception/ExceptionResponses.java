package co.com.redeban.usecase.disburser.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ExceptionResponses {
  DISBURSEMENT_INVALID(400, "DISP-DISBURSER-validate_disburser_info-B400", "Disbursement validation failed, check the payload"),
  DISBURSER_NOT_FOUND(404, "DISP-DISBURSER-find_by_nit_and_digitalToken-B404", "Disburser not found with the provided nit and digitalToken"),
  DISBURSER_REPOSITORY_FAILED(500, "DISP-DISBURSER-find_by_nit_and_digitalToken-I500", "Failed to retrieve disburser from repository"),
  DISBURSER_INVALID(500, "DISP-DISBURSER-validate_disburser-I500", "Disburser incoming from DB is invalid or inactive"),
  DISBURSEMENT_MESSAGE_SENDER_FAILED(500, "DISP-DISBURSER-send_process_valid_recipient-I500", "Failed to send disbursement message");

  private final Integer httpStatus;
  private final String responseCode;
  private final String message;
}
