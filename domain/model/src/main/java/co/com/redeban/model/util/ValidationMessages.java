package co.com.redeban.model.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ValidationMessages {
  SERIAL_INVALID("SERIAL_INVALID", "Serial is required"),
  KEY_INVALID("KEY_INVALID", "Key is required"),
  AMOUNT_NULL("AMOUNT_NULL", "Amount is required"),
  AMOUNT_NOT_POSITIVE("AMOUNT_NOT_POSITIVE", "Amount must be positive");


  private final String errorCode;
  private final String errorMessage;
}
