package co.com.redeban.usecase.payer.exception;

public class PayoutInvalidException extends CustomException {

  public PayoutInvalidException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
