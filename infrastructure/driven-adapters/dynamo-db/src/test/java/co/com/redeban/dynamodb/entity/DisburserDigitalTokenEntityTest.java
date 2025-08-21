package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class DisburserDigitalTokenEntityTest {

  private final String nit = "test-nit";
  private final String type = "test-type";
  private final AccountEntity account = new AccountEntity("test-cu", "test-fiid", "CAHO", "987654321", "2025-08-01");
  private final Boolean isActive = true;
  private final LimitsEntity limits = new LimitsEntity(1000, 500, 100, 50);

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    DisburserDigitalTokenEntity entity = new DisburserDigitalTokenEntity(nit, type, account, isActive, limits);

    assertEquals(nit, entity.getNit());
    assertEquals(type, entity.getType());
    assertEquals(account, entity.getAccount());
    assertEquals(isActive, entity.getIsActive());
    assertEquals(limits, entity.getLimits());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    DisburserDigitalTokenEntity entity = new DisburserDigitalTokenEntity();

    assertNull(entity.getNit());
    assertNull(entity.getType());
    assertNull(entity.getAccount());
    assertNull(entity.getIsActive());
    assertNull(entity.getLimits());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    DisburserDigitalTokenEntity entity = new DisburserDigitalTokenEntity();
    entity.setNit(nit);
    entity.setType(type);
    entity.setAccount(account);
    entity.setIsActive(isActive);
    entity.setLimits(limits);

    assertEquals(nit, entity.getNit());
    assertEquals(type, entity.getType());
    assertEquals(account, entity.getAccount());
    assertEquals(isActive, entity.getIsActive());
    assertEquals(limits, entity.getLimits());
  }
}