package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class ContactEntityTest {
  private final String address = "test-address";
  private final String postalCode = "test-postalCode";
  private final String daneCode = "test-daneCode";
  private final String townName = "test-townName";
  private final String country = "test-country";
  private final String mobileNumber = "test-mobileNumber";
  private final String email = "test@test.com";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    ContactEntity contact = new ContactEntity(address,
                                              postalCode,
                                              daneCode,
                                              townName,
                                              country,
                                              mobileNumber,
                                              email);


    assertEquals(address, contact.getAddress());
    assertEquals(postalCode, contact.getPostalCode());
    assertEquals(daneCode, contact.getDaneCode());
    assertEquals(townName, contact.getTownName());
    assertEquals(country, contact.getCountry());
    assertEquals(mobileNumber, contact.getMobileNumber());
    assertEquals(email, contact.getEmail());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    ContactEntity contact = new ContactEntity();

    assertNull(contact.getAddress());
    assertNull(contact.getPostalCode());
    assertNull(contact.getDaneCode());
    assertNull(contact.getTownName());
    assertNull(contact.getCountry());
    assertNull(contact.getMobileNumber());
    assertNull(contact.getEmail());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    ContactEntity contact = new ContactEntity();
    contact.setAddress(address);
    contact.setPostalCode(postalCode);
    contact.setDaneCode(daneCode);
    contact.setTownName(townName);
    contact.setCountry(country);
    contact.setMobileNumber(mobileNumber);
    contact.setEmail(email);

    assertEquals(address, contact.getAddress());
    assertEquals(postalCode, contact.getPostalCode());
    assertEquals(daneCode, contact.getDaneCode());
    assertEquals(townName, contact.getTownName());
    assertEquals(country, contact.getCountry());
    assertEquals(mobileNumber, contact.getMobileNumber());
    assertEquals(email, contact.getEmail());
  }
}