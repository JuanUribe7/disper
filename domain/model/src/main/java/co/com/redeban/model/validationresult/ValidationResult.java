package co.com.redeban.model.validationresult;

import java.util.Collections;
import java.util.List;

public class ValidationResult {
  private final boolean valid;
  private final List<ValidationError> errors;

  private ValidationResult(boolean valid, List<ValidationError> errors) {
    this.valid = valid;
    this.errors = errors;
  }

  public static ValidationResult success() {
    return new ValidationResult(true, Collections.emptyList());
  }

  public static ValidationResult failure(List<ValidationError> errors) {
    return new ValidationResult(false, errors);
  }

  public boolean isValid() {
    return valid;
  }

  public List<ValidationError> getErrors() {
    return errors;
  }

  public static class ValidationError {
    private final String code;
    private final String message;

    public ValidationError(String code, String message) {
      this.code = code;
      this.message = message;
    }

    public String getCode() {
      return code;
    }

    public String getMessage() {
      return message;
    }
  }
}