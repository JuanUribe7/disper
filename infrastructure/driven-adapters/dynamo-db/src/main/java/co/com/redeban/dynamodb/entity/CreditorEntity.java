package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.math.BigDecimal;
@DynamoDbBean
public class CreditorEntity {
    private String serial;
    private String key;
    private BigDecimal amount;
    private BigDecimal taxRate;
    private String currency;
    private BigDecimal tip;

    public  CreditorEntity() {
    }

    public CreditorEntity(BigDecimal amount, String key, String serial, BigDecimal taxRate, String currency, BigDecimal tip) {
        this.amount = amount;
        this.key = key;
        this.serial = serial;
        this.taxRate = taxRate;
        this.currency = currency;
        this.tip = tip;
    }

    @DynamoDbAttribute("serial")
    public String getSerial() {
        return serial;
    }
    public void setSerial(String serial) {
        this.serial = serial;
    }
    @DynamoDbAttribute("key")
    public String getKey() {
        return key;
    }
    public void setKey(String key) {
        this.key = key;
    }
    @DynamoDbAttribute("amount")
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    @DynamoDbAttribute("taxRate")
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    @DynamoDbAttribute("currency")
    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    @DynamoDbAttribute("tip")
    public BigDecimal getTip() {
        return tip;
    }
    public void setTip(BigDecimal tip) {
        this.tip = tip;
    }


}




