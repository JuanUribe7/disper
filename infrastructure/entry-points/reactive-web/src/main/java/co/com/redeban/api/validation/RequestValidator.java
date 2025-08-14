package co.com.redeban.api.validation;

import co.com.redeban.api.exceptionhandler.CustomResponses;
import co.com.redeban.usecase.disburser.exception.CustomException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RequestValidator {
  private final Validator validator;

  @SneakyThrows
  public <T> T validate(T object) {
    Set<ConstraintViolation<T>> violations = validator.validate(object);
    if (!violations.isEmpty()) {
      String constraintsViolationsMessages = violations.stream()
                                                       .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                                                       .collect(Collectors.joining(", "));
      throw new CustomException(CustomResponses.BASIC_VALIDATION_ERROR.getHttpStatus(),
                                CustomResponses.BASIC_VALIDATION_ERROR.getCustomStatusCode(),
                                constraintsViolationsMessages);
    }
    return object;
  }
}
