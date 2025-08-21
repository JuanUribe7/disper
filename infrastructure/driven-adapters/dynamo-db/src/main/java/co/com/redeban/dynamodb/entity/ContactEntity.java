package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@DynamoDbBean
public class ContactEntity {
  private String address;
  private String postalCode;
  private String daneCode;
  private String townName;
  private String country;
  private String mobileNumber;
  private String email;

  public ContactEntity() {
  }

  public ContactEntity(String address, String postalCode, String daneCode, String townName, String country, String mobileNumber, String email) {
    this.address = address;
    this.postalCode = postalCode;
    this.daneCode = daneCode;
    this.townName = townName;
    this.country = country;
    this.mobileNumber = mobileNumber;
    this.email = email;
  }

  @DynamoDbAttribute("address")
  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  @DynamoDbAttribute("postalCode")
  public String getPostalCode() {
    return postalCode;
  }

  public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
  }

  @DynamoDbAttribute("daneCode")
  public String getDaneCode() {
    return daneCode;
  }

  public void setDaneCode(String daneCode) {
    this.daneCode = daneCode;
  }

  @DynamoDbAttribute("townName")
  public String getTownName() {
    return townName;
  }

  public void setTownName(String townName) {
    this.townName = townName;
  }

  @DynamoDbAttribute("country")
  public String getCountry() {
    return country;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  @DynamoDbAttribute("mobileNumber")
  public String getMobileNumber() {
    return mobileNumber;
  }

  public void setMobileNumber(String mobileNumber) {
    this.mobileNumber = mobileNumber;
  }

  @DynamoDbAttribute("email")
  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
