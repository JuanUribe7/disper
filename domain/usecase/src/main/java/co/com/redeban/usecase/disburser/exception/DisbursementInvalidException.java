package co.com.redeban.usecase.disburser.exception;

public class DisbursementInvalidException extends CustomException{

  public DisbursementInvalidException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
