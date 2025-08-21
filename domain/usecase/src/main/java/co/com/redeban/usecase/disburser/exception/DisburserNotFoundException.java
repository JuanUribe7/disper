package co.com.redeban.usecase.disburser.exception;

public class DisburserNotFoundException extends CustomException{

  public DisburserNotFoundException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
