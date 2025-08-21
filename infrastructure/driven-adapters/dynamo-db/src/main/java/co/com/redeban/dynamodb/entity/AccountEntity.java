package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@DynamoDbBean
public class AccountEntity {
  private String cu;
  private String fiid;
  private String typeAccount;
  private String accountNumber;
  private String ageAccount;

  public AccountEntity() {
  }

  public AccountEntity(String cu, String fiid, String typeAccount, String accountNumber, String ageAccount) {
    this.cu = cu;
    this.fiid = fiid;
    this.typeAccount = typeAccount;
    this.accountNumber = accountNumber;
    this.ageAccount = ageAccount;
  }

  @DynamoDbAttribute("cu")
  public String getCu() {
    return cu;
  }

  public void setCu(String cu) {
    this.cu = cu;
  }

  @DynamoDbAttribute("fiid")
  public String getFiid() {
    return fiid;
  }

  public void setFiid(String fiid) {
    this.fiid = fiid;
  }

  @DynamoDbAttribute("typeAccount")
  public String getTypeAccount() {
    return typeAccount;
  }

  public void setTypeAccount(String typeAccount) {
    this.typeAccount = typeAccount;
  }

  @DynamoDbAttribute("accountNumber")
  public String getAccountNumber() {
    return accountNumber;
  }

  public void setAccountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
  }

  @DynamoDbAttribute("ageAccount")
  public String getAgeAccount() {
    return ageAccount;
  }

  public void setAgeAccount(String ageAccount) {
    this.ageAccount = ageAccount;
  }
}
