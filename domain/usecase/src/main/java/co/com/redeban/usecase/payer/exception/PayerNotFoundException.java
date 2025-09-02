package co.com.redeban.usecase.payer.exception;

public class PayerNotFoundException extends CustomException {

  public PayerNotFoundException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
