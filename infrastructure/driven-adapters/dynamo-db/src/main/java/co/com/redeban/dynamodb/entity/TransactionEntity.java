package co.com.redeban.dynamodb.entity;


import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;


@DynamoDbBean
public class TransactionEntity {
    private String requestId;
    private String transactionId;
    private String nit;
    private String originDateTime;
    private String createdAt;
    private String dispersionDateTime;
    private String createdAtDateTime;
    private String updatedAtDateTime;
    private String dispersionReference;


    private CreditorEntity creditor;

    private String status;

    @DynamoDbPartitionKey
    public String getRequestId() {
        return requestId;
    }
    
    @DynamoDbSortKey
    public String getTransactionId() {
        return transactionId;
    }

    public String getNit() {
        return nit;
    }
    public void setNit(String nit) {
        this.nit = nit;
    }
    public String getOriginDateTime() {
        return originDateTime;
    }
    public String getDispersionDateTime() {
        return dispersionDateTime;
    }
    public String getCreatedAtDateTime() {
        return createdAtDateTime;
    }
    public String getDispersionReference() {
        return dispersionReference;
    }
    public CreditorEntity getCreditor() {
        return creditor;
    }
    public String getStatus() {
        return status;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = "CreatedAtIndex")
    public String getCreatedAt() {
        return createdAt;
    }
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    public void setOriginDateTime(String originDateTime) {
        this.originDateTime = originDateTime;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    public void setDispersionDateTime(String dispersionDateTime) {
        this.dispersionDateTime = dispersionDateTime;
    }
    public void setCreatedAtDateTime(String createdAtDateTime) {
        this.createdAtDateTime = createdAtDateTime;
    }

    public void setUpdatedAtDateTime(String updatedAtDateTime) {
        this.updatedAtDateTime = updatedAtDateTime;
    }

    public String getUpdatedAtDateTime() {
        return updatedAtDateTime;
    }
    public void setDispersionReference(String dispersionReference) {
        this.dispersionReference = dispersionReference;
    }
    public void setCreditor(CreditorEntity creditor) {
        this.creditor = creditor;
    }
    public void setStatus(String status) {
        this.status = status;
    }

}