package co.com.redeban.usecase.disburser.exception;

public class FatalException extends CustomException{

  public FatalException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
