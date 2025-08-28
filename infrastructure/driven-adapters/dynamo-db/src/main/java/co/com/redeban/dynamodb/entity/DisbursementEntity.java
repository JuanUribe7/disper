package co.com.redeban.dynamodb.entity;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;
import java.math.BigDecimal;

@DynamoDbBean
public class DisbursementEntity {

    private String nit;
    private String requestId;
    private String originDateTime;
    private String dispersionDateTime;
    private String createdAtDateTime;
    private String dispersionReference;
    private Integer sprintNumberOfTransactions;
    private BigDecimal totalAmount;
    private String origin;
    private String xForwarderFor;
    private ContactEntity debtor;
    private AccountEntity account;

    public DisbursementEntity() {}

    public DisbursementEntity(String nit, String requestId, String originDateTime, String dispersionDateTime, String createdAtDateTime, String dispersionReference, Integer sprintNumberOfTransactions, BigDecimal totalAmount, String origin, String xForwarderFor, ContactEntity debtor, AccountEntity account) {
        this.nit = nit;
        this.requestId = requestId;
        this.originDateTime = originDateTime;
        this.dispersionDateTime = dispersionDateTime;
        this.createdAtDateTime = createdAtDateTime;
        this.dispersionReference = dispersionReference;
        this.sprintNumberOfTransactions = sprintNumberOfTransactions;
        this.totalAmount = totalAmount;
        this.origin = origin;
        this.xForwarderFor = xForwarderFor;
        this.debtor = debtor;
        this.account= account;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("nit")
    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    @DynamoDbSortKey
    @DynamoDbAttribute("requestId")
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    @DynamoDbAttribute("originDateTime")
    public String getOriginDateTime() { return originDateTime; }
    public void setOriginDateTime(String originDateTime) { this.originDateTime = originDateTime; }

    @DynamoDbAttribute("dispersionDateTime")
    public String getDispersionDateTime() { return dispersionDateTime; }
    public void setDispersionDateTime(String dispersionDateTime) { this.dispersionDateTime = dispersionDateTime; }

    @DynamoDbAttribute("createdAtDateTime")
    public String getCreatedAtDateTime() { return createdAtDateTime; }
    public void setCreatedAtDateTime(String createdAtDateTime) { this.createdAtDateTime = createdAtDateTime; }

    @DynamoDbAttribute("dispersionReference")
    public String getDispersionReference() { return dispersionReference; }
    public void setDispersionReference(String dispersionReference) { this.dispersionReference = dispersionReference; }

    @DynamoDbAttribute("sprintNumberOfTransactions")
    public Integer getSprintNumberOfTransactions() { return sprintNumberOfTransactions; }
    public void setSprintNumberOfTransactions(Integer sprintNumberOfTransactions) { this.sprintNumberOfTransactions = sprintNumberOfTransactions; }

    @DynamoDbAttribute("totalAmount")
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    @DynamoDbAttribute("Origin")
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    @DynamoDbAttribute("X-Forwarded-For")
    public String getxForwarderFor() { return xForwarderFor; }
    public void setxForwarderFor(String xForwarderFor) { this.xForwarderFor =xForwarderFor ; }


    @DynamoDbAttribute("debtor")
    public ContactEntity getDebtor() { return debtor; }
    public void setDebtor(ContactEntity debtor) { this.debtor = debtor; }

    @DynamoDbAttribute(("digitalToken"))
    public AccountEntity getAccount() { return account; }
    public void setAccount(AccountEntity account) { this.account = account; }
}