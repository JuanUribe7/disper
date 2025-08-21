package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class LimitsEntityTest {

  private final Integer maxAccountAmount = 1000;
  private final Integer maxTransactionAmount = 500;
  private final Integer minAccountAmount = 100;
  private final Integer minTransactionAmount = 50;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    LimitsEntity entity = new LimitsEntity(maxAccountAmount, maxTransactionAmount, minAccountAmount, minTransactionAmount);

    assertEquals(maxAccountAmount, entity.getMaxAccountAmount());
    assertEquals(maxTransactionAmount, entity.getMaxTransactionAmount());
    assertEquals(minAccountAmount, entity.getMinAccountAmount());
    assertEquals(minTransactionAmount, entity.getMinTransactionAmount());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    LimitsEntity entity = new LimitsEntity();

    assertNull(entity.getMaxAccountAmount());
    assertNull(entity.getMaxTransactionAmount());
    assertNull(entity.getMinAccountAmount());
    assertNull(entity.getMinTransactionAmount());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    LimitsEntity entity = new LimitsEntity();
    entity.setMaxAccountAmount(maxAccountAmount);
    entity.setMaxTransactionAmount(maxTransactionAmount);
    entity.setMinAccountAmount(minAccountAmount);
    entity.setMinTransactionAmount(minTransactionAmount);

    assertEquals(maxAccountAmount, entity.getMaxAccountAmount());
    assertEquals(maxTransactionAmount, entity.getMaxTransactionAmount());
    assertEquals(minAccountAmount, entity.getMinAccountAmount());
    assertEquals(minTransactionAmount, entity.getMinTransactionAmount());
  }
}
