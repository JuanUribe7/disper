package co.com.redeban.usecase.payer.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ExceptionResponses {
  DISBURSEMENT_INVALID(400, "DISP-Payer-validate_Payer_info-B400", "Disbursement validation failed, check the payload"),
  PAYER_NOT_FOUND(404, "DISP-Payer-find_by_nit_and_digitalToken-B404", "Payer not found with the provided nit and digitalToken"),
  PAYER_REPOSITORY_FAILED(500, "DISP-Payer-find_by_nit_and_digitalToken-I500", "Failed to retrieve Payer from repository"),
  PAYER_INVALID(500, "DISP-Payer-validate_Payer-I500", "Payer incoming from DB is invalid or inactive"),
  DISBURSEMENT_MESSAGE_SENDER_FAILED(500, "DISP-Payer-send_process_valid_recipient-I500", "Failed to send disbursement message");

  private final Integer httpStatus;
  private final String responseCode;
  private final String message;
}
