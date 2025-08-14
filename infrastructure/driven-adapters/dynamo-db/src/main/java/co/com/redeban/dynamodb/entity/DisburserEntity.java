package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class DisburserEntity {
  private String nit;
  private String uniqueCode;
  private String bankAccountNumber;
  private String bankName;
  private String merchantName;
  private String email;
  private String key;

  public DisburserEntity() {
  }

  public DisburserEntity(String nit,
                         String uniqueCode,
                         String bankAccountNumber,
                         String bankName,
                         String merchantName,
                         String email,
                         String key) {
    this.nit = nit;
    this.uniqueCode = uniqueCode;
    this.bankAccountNumber = bankAccountNumber;
    this.bankName = bankName;
    this.merchantName = merchantName;
    this.email = email;
    this.key = key;
  }

  @DynamoDbPartitionKey
  @DynamoDbSecondarySortKey(indexNames = "key-nit-index")
  @DynamoDbAttribute("nit")
  public String getNit() {
    return nit;
  }

  public void setNit(String nit) {
    this.nit = nit;
  }

  @DynamoDbAttribute("unique_code")
  public String getUniqueCode() {
    return uniqueCode;
  }

  public void setUniqueCode(String uniqueCode) {
    this.uniqueCode = uniqueCode;
  }

  @DynamoDbAttribute("bank_account_number")
  public String getBankAccountNumber() {
    return bankAccountNumber;
  }

  public void setBankAccountNumber(String bankAccountNumber) {
    this.bankAccountNumber = bankAccountNumber;
  }

  @DynamoDbAttribute("bank_name")
  public String getBankName() {
    return bankName;
  }

  public void setBankName(String bankName) {
    this.bankName = bankName;
  }

  @DynamoDbAttribute("merchant_name")
  public String getMerchantName() {
    return merchantName;
  }

  public void setMerchantName(String merchantName) {
    this.merchantName = merchantName;
  }

  @DynamoDbAttribute("email")
  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  @DynamoDbSortKey
  @DynamoDbSecondaryPartitionKey(indexNames = "key-nit-index")
  @DynamoDbAttribute("key")
  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }
}
