package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class AccountEntityTest {

  private final String cu = "test-cu";
  private final String fiid = "test-fiid";
  private final String typeAccount = "CAHO";
  private final String accountNumber = "987654321";
  private final String ageAccount = "2025-08-01";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    AccountEntity entity = new AccountEntity(cu, fiid, typeAccount, accountNumber, ageAccount);

    assertEquals(cu, entity.getCu());
    assertEquals(fiid, entity.getFiid());
    assertEquals(typeAccount, entity.getTypeAccount());
    assertEquals(accountNumber, entity.getAccountNumber());
    assertEquals(ageAccount, entity.getAgeAccount());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    AccountEntity entity = new AccountEntity();

    assertNull(entity.getCu());
    assertNull(entity.getFiid());
    assertNull(entity.getTypeAccount());
    assertNull(entity.getAccountNumber());
    assertNull(entity.getAgeAccount());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    AccountEntity entity = new AccountEntity();
    entity.setCu(cu);
    entity.setFiid(fiid);
    entity.setTypeAccount(typeAccount);
    entity.setAccountNumber(accountNumber);
    entity.setAgeAccount(ageAccount);

    assertEquals(cu, entity.getCu());
    assertEquals(fiid, entity.getFiid());
    assertEquals(typeAccount, entity.getTypeAccount());
    assertEquals(accountNumber, entity.getAccountNumber());
    assertEquals(ageAccount, entity.getAgeAccount());
  }
}

