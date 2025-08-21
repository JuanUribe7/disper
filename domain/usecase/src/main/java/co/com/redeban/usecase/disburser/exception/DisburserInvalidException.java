package co.com.redeban.usecase.disburser.exception;

public class DisburserInvalidException extends CustomException{

  public DisburserInvalidException(Integer httpStatus, String customStatusCode, String message) {
    super(httpStatus, customStatusCode, message);
  }
}
