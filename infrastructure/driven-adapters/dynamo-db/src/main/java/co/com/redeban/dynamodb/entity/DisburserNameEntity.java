package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class DisburserNameEntity {
  private String nit;
  private String type;
  private ContactEntity contact;
  private Boolean isActive;
  private WebhookEntity webhook;

  public DisburserNameEntity() {
  }

  public DisburserNameEntity(String nit, String type, ContactEntity contact, Boolean isActive, WebhookEntity webhook) {
    this.nit = nit;
    this.type = type;
    this.contact = contact;
    this.isActive = isActive;
    this.webhook = webhook;
  }

  @DynamoDbPartitionKey
  @DynamoDbAttribute("nit")
  public String getNit() {
    return nit;
  }

  public void setNit(String nit) {
    this.nit = nit;
  }

  @DynamoDbSortKey
  @DynamoDbAttribute("type")
  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  @DynamoDbAttribute("contact")
  public ContactEntity getContact() {
    return contact;
  }

  public void setContact(ContactEntity contact) {
    this.contact = contact;
  }

  @DynamoDbAttribute("isActive")
  public Boolean getIsActive() {
    return isActive;
  }

  public void setIsActive(Boolean isActive) {
    this.isActive = isActive;
  }

  @DynamoDbAttribute("webhook")
  public WebhookEntity getWebhook() {
    return webhook;
  }

  public void setWebhook(WebhookEntity webhook) {
    this.webhook = webhook;
  }
}
