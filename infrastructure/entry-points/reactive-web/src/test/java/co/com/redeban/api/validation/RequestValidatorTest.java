package co.com.redeban.api.validation;

import co.com.redeban.api.dto.PayoutValidateRequestDTO;
import co.com.redeban.usecase.payer.exception.CustomException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestValidatorTest {

  @Mock
  private Validator validator;

  @InjectMocks
  private RequestValidator requestValidator;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldReturnObjectWhenValidationPasses() {
    PayoutValidateRequestDTO testObject = new PayoutValidateRequestDTO();

    when(validator.validate(testObject)).thenReturn(Collections.emptySet());
    PayoutValidateRequestDTO result = requestValidator.validate(testObject);

    assertNotNull(result);
    verify(validator).validate(testObject);
  }

  @Test
  void shouldThrowCustomExceptionWhenValidationFails() {
    PayoutValidateRequestDTO testObject = new PayoutValidateRequestDTO();

    @SuppressWarnings("unchecked")
    ConstraintViolation<PayoutValidateRequestDTO> violation = mock(ConstraintViolation.class);
    when(violation.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
    when(violation.getPropertyPath().toString()).thenReturn("field");
    when(violation.getMessage()).thenReturn("must not be null");

    Set<ConstraintViolation<PayoutValidateRequestDTO>> violations = new HashSet<>();
    violations.add(violation);

    when(validator.validate(testObject)).thenReturn(violations);

    CustomException exception = assertThrows(CustomException.class, () -> requestValidator.validate(testObject));
    assertTrue(exception.getMessage().contains("field: must not be null"));
    verify(validator).validate(testObject);
  }
}