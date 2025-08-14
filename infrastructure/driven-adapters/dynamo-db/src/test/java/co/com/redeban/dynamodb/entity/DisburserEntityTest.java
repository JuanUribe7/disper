package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class DisburserEntityTest {
  private final String nit = "test-nit";
  private final String uniqueCode = "test-unique-code";
  private final String bankAccountNumber = "1234567890";
  private final String bankName = "Test Bank";
  private final String merchantName = "Test Merchant";
  private final String email = "test@test.com";
  private final String key = "test-key";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    DisburserEntity disburser = new DisburserEntity(nit, uniqueCode, bankAccountNumber, bankName, merchantName, email, key);
    assertEquals(nit, disburser.getNit());
    assertEquals(uniqueCode, disburser.getUniqueCode());
    assertEquals(bankAccountNumber, disburser.getBankAccountNumber());
    assertEquals(bankName, disburser.getBankName());
    assertEquals(merchantName, disburser.getMerchantName());
    assertEquals(email, disburser.getEmail());
    assertEquals(key, disburser.getKey());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    DisburserEntity disburser = new DisburserEntity();
    assertNull(disburser.getNit());
    assertNull(disburser.getUniqueCode());
    assertNull(disburser.getBankAccountNumber());
    assertNull(disburser.getBankName());
    assertNull(disburser.getMerchantName());
    assertNull(disburser.getEmail());
    assertNull(disburser.getKey());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    DisburserEntity disburser = new DisburserEntity();
    disburser.setNit(nit);
    disburser.setUniqueCode(uniqueCode);
    disburser.setBankAccountNumber(bankAccountNumber);
    disburser.setBankName(bankName);
    disburser.setMerchantName(merchantName);
    disburser.setEmail(email);
    disburser.setKey(key);

    assertEquals(nit, disburser.getNit());
    assertEquals(uniqueCode, disburser.getUniqueCode());
    assertEquals(bankAccountNumber, disburser.getBankAccountNumber());
    assertEquals(bankName, disburser.getBankName());
    assertEquals(merchantName, disburser.getMerchantName());
    assertEquals(email, disburser.getEmail());
    assertEquals(key, disburser.getKey());
  }
}