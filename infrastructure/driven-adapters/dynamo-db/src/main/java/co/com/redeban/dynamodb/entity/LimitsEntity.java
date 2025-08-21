package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@DynamoDbBean
public class LimitsEntity {
  private Integer maxAccountAmount;
  private Integer maxTransactionAmount;
  private Integer minAccountAmount;
  private Integer minTransactionAmount;

  public LimitsEntity() {
  }

  public LimitsEntity(Integer maxAccountAmount, Integer maxTransactionAmount, Integer minAccountAmount, Integer minTransactionAmount) {
    this.maxAccountAmount = maxAccountAmount;
    this.maxTransactionAmount = maxTransactionAmount;
    this.minAccountAmount = minAccountAmount;
    this.minTransactionAmount = minTransactionAmount;
  }

  @DynamoDbAttribute("maxAccountAmount")
  public Integer getMaxAccountAmount() {
    return maxAccountAmount;
  }

  public void setMaxAccountAmount(Integer maxAccountAmount) {
    this.maxAccountAmount = maxAccountAmount;
  }

  @DynamoDbAttribute("maxTransactionAmount")
  public Integer getMaxTransactionAmount() {
    return maxTransactionAmount;
  }

  public void setMaxTransactionAmount(Integer maxTransactionAmount) {
    this.maxTransactionAmount = maxTransactionAmount;
  }

  @DynamoDbAttribute("minAccountAmount")
  public Integer getMinAccountAmount() {
    return minAccountAmount;
  }

  public void setMinAccountAmount(Integer minAccountAmount) {
    this.minAccountAmount = minAccountAmount;
  }

  @DynamoDbAttribute("minTransactionAmount")
  public Integer getMinTransactionAmount() {
    return minTransactionAmount;
  }

  public void setMinTransactionAmount(Integer minTransactionAmount) {
    this.minTransactionAmount = minTransactionAmount;
  }
}
