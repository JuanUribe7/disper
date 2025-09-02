package co.com.redeban.usecase.payer.exception;

public class PayerInvalidException extends CustomException {

  public PayerInvalidException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
