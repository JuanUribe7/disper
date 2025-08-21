package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class DisburserNameEntityTest {

  private final String nit = "test-nit";
  private final String type = "test-type";
  private final ContactEntity contact = new ContactEntity("test-address", "test-postalCode", "test-daneCode", "test-townName", "test-country", "test-mobileNumber", "test@test.com");
  private final Boolean isActive = true;
  private final WebhookEntity webhook = new WebhookEntity("test-apiKey", "test-cert", "test-key", "test-url");

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    DisburserNameEntity entity = new DisburserNameEntity(nit, type, contact, isActive, webhook);

    assertEquals(nit, entity.getNit());
    assertEquals(type, entity.getType());
    assertEquals(contact, entity.getContact());
    assertEquals(isActive, entity.getIsActive());
    assertEquals(webhook, entity.getWebhook());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    DisburserNameEntity entity = new DisburserNameEntity();

    assertNull(entity.getNit());
    assertNull(entity.getType());
    assertNull(entity.getContact());
    assertNull(entity.getIsActive());
    assertNull(entity.getWebhook());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    DisburserNameEntity entity = new DisburserNameEntity();
    entity.setNit(nit);
    entity.setType(type);
    entity.setContact(contact);
    entity.setIsActive(isActive);
    entity.setWebhook(webhook);

    assertEquals(nit, entity.getNit());
    assertEquals(type, entity.getType());
    assertEquals(contact, entity.getContact());
    assertEquals(isActive, entity.getIsActive());
    assertEquals(webhook, entity.getWebhook());
  }
}
