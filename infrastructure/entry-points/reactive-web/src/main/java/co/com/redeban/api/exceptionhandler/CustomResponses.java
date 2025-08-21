package co.com.redeban.api.exceptionhandler;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CustomResponses {
  DISBURSEMENT_SUCCESS(200, "DISP-DISBURSER-send_disbursement-S200", "Disbursement validated and sent successfully"),
  DISBURSEMENT_PARTIAL(207, "DISP-DISBURSER-send_disbursement-S207", "Disbursement processed with partial success"),
  DISBURSEMENT_FAILED(400, "DISP-DISBURSER-send_disbursement-B400", "Disbursement failed, no items were sent"),
  BASIC_VALIDATION_ERROR(400, "DISP-DISBURSER-validate_disbursement-B400", "Basic validation error at disbursement"),;

  private final Integer httpStatus;
  private final String responseCode;
  private final String message;
}
