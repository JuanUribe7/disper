package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class DisburserDigitalTokenEntity {
  private String nit;
  private String type;
  private AccountEntity account;
  private Boolean isActive;
  private LimitsEntity limits;

  public DisburserDigitalTokenEntity() {
  }

  public DisburserDigitalTokenEntity(String nit, String type, AccountEntity account, Boolean isActive, LimitsEntity limits) {
    this.nit = nit;
    this.type = type;
    this.account = account;
    this.isActive = isActive;
    this.limits = limits;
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

  @DynamoDbAttribute("account")
  public AccountEntity getAccount() {
    return account;
  }

  public void setAccount(AccountEntity account) {
    this.account = account;
  }

  @DynamoDbAttribute("isActive")
  public Boolean getIsActive() {
    return isActive;
  }

  public void setIsActive(Boolean isActive) {
    this.isActive = isActive;
  }

  @DynamoDbAttribute("limits")
  public LimitsEntity getLimits() {
    return limits;
  }

  public void setLimits(LimitsEntity limits) {
    this.limits = limits;
  }
}
