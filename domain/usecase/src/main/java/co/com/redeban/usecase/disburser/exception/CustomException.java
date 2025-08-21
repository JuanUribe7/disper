package co.com.redeban.usecase.disburser.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

  private final Integer httpStatus;
  private final String customStatusCode;

  public CustomException(Integer httpStatus, String customStatusCode, String message) {
    super(message);
    this.httpStatus = httpStatus;
    this.customStatusCode = customStatusCode;
  }
}
