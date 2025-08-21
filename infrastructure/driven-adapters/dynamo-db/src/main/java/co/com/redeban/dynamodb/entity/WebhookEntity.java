package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@DynamoDbBean
public class WebhookEntity {
  private String apiKey;
  private String cert;
  private String key;
  private String url;

  public WebhookEntity() {
  }

  public WebhookEntity(String apiKey, String cert, String key, String url) {
    this.apiKey = apiKey;
    this.cert = cert;
    this.key = key;
    this.url = url;
  }

  @DynamoDbAttribute("apiKey")
  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  @DynamoDbAttribute("cert")
  public String getCert() {
    return cert;
  }

  public void setCert(String cert) {
    this.cert = cert;
  }

  @DynamoDbAttribute("key")
  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  @DynamoDbAttribute("url")
  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}
