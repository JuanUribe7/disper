package co.com.redeban.model.transaction;

import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Getter
@Setter
public class Transaction {
    private String requestId;
    private String transactionId;
    private String originDateTime;
    private String dispersionDateTime;
    private String createdAtDateTime;
    private String dispersionReference;
    private Long sprintNumberOfTransactions;
    private String origin;
    private String xForwardedFor;
    
    // Debtor fields
    private String debtorName;
    private String debtorNit;
    private String debtorCu;
    private String debtorFiid;
    private String debtorAccountType;
    private String debtorAccountNumber;
    private String debtorAgeAccount;
    
    // Creditor fields  
    private String creditorSerial;
    private String creditorKey;
    private BigDecimal creditorAmount;
    private BigDecimal creditorTaxRate;
    
    // Status for tracking
    private String status; // PENDING, SENT, FAILED
    private String messageId; // SQS message ID after sending
}