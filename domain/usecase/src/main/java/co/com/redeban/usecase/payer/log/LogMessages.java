package co.com.redeban.usecase.payer.log;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum LogMessages {
    
    // ========== DISBURSEMENT PROCESSING ==========
    DISBURSEMENT_PROCESSING_STARTED("DISP-001", "Processing disbursement {} with digitalToken: {}"),
    DISBURSEMENT_PROCESSING_COMPLETED("DISP-002", "Completed processing all recipients for disbursement: {}"),
    DISBURSEMENT_VALIDATION_FAILED("DISP-003", "Validation failed for disbursement: {} - Codes: [{}], Messages: [{}]"),
    
    // ========== PAYER OPERATIONS ==========
    PAYER_NOT_FOUND("PAYER-001", "Payer not found with digitalToken: {}"),
    PAYER_INVALID_FROM_DB("PAYER-002", "Payer incoming from DB is invalid or inactive: {}"),
    PAYER_VALIDATION_STARTED("PAYER-003", "Starting Payer info validation for digitalToken: {}"),
    PAYER_CACHED("PAYER-004", "Payer with digitalToken {} cached"),
    PAYER_REPOSITORY_ERROR("PAYER-005", "Error finding Payer by digitalToken {}: {}"),
    
    // ========== VALIDATION OPERATIONS ==========
    VALIDATION_CU_MISMATCH("VAL-001", "Disbursement CU: '{}', Payer Account CU: '{}'"),
    VALIDATION_AMOUNT_MISMATCH("VAL-002", "Disbursement Total Amount: {}, Calculated Recipients Sum: {}"),
    VALIDATION_RECIPIENT_FAILED("VAL-003", "Validation failed for recipient {} at disbursement {} with serial {}"),
    
    // ========== RECIPIENT PROCESSING ==========
    RECIPIENT_MESSAGE_SENT_SUCCESS("REC-001", "Message sent successfully for recipient {} at disbursement {} with serial {}"),
    RECIPIENT_MESSAGE_SEND_ERROR("REC-002", "Error sending message for recipient {} at disbursement {} with serial {}: {}"),
    
    // ========== TRANSACTION OPERATIONS ==========
    TRANSACTION_SAVED_SUCCESS("TXN-001", "Transaction saved to DynamoDB for transactionId: {}"),
    
    // ========== ID GENERATION ==========
    ID_GENERATION_DISBURSEMENT_ERROR("ID-001", "Error generating deterministic disbursement ID, falling back to UUID"),
    ID_GENERATION_TRANSACTION_ERROR("ID-002", "Error generating deterministic transaction ID, falling back to UUID"),
    
    // ========== SQS PROCESSING ==========
    SQS_MESSAGE_PROCESSING("SQS-001", "Processing SQS message: {}"),
    SQS_CSV_PROCESSED_SUCCESS("SQS-002", "Successfully processed CSV from S3"),
    SQS_CSV_PROCESSING_ERROR("SQS-003", "Error processing CSV from S3"),
    
    // ========== S3 OPERATIONS ==========
    S3_FILE_DOWNLOAD_SUCCESS("S3-001", "Successfully downloaded file from S3: bucket={}, key={}"),
    S3_FILE_DOWNLOAD_ERROR("S3-002", "Error downloading file from S3: bucket={}, key={}, error={}"),
    
    // ========== CSV PROCESSING ==========
    CSV_PARSING_STARTED("CSV-001", "Starting CSV parsing for file: {}"),
    CSV_PARSING_SUCCESS("CSV-002", "CSV parsing completed. Records found: {}"),
    CSV_PARSING_ERROR("CSV-003", "Error parsing CSV file: {}"),
    CSV_RECORD_VALIDATION_ERROR("CSV-004", "Validation error in CSV row {}: {}"),
    
    // ========== CACHE OPERATIONS ==========
    CACHE_HIT("CACHE-001", "Cache hit for key: {}"),
    CACHE_MISS("CACHE-002", "Cache miss for key: {}"),
    CACHE_PUT("CACHE-003", "Value cached for key: {}"),
    
    // ========== DYNAMO DB OPERATIONS ==========
    DYNAMODB_SAVE_SUCCESS("DDB-001", "Successfully saved to DynamoDB table: {}"),
    DYNAMODB_SAVE_ERROR("DDB-002", "Error saving to DynamoDB table: {}, error: {}"),
    DYNAMODB_QUERY_SUCCESS("DDB-003", "Successfully queried DynamoDB table: {}"),
    DYNAMODB_QUERY_ERROR("DDB-004", "Error querying DynamoDB table: {}, error: {}");

    private final String code;
    private final String messageTemplate;

    /**
     * Formats the log message with the provided arguments
     * @param args Arguments to be replaced in the message template
     * @return Formatted log message
     */
    public String format(Object... args) {
        return String.format(messageTemplate.replace("{}", "%s"), args);
    }

    /**
     * Returns the log message template for use with SLF4J placeholders
     * @return Message template with {} placeholders
     */
    public String getTemplate() {
        return messageTemplate;
    }

    /**
     * Returns a formatted message with code prefix
     * @param args Arguments for the message
     * @return Formatted message with code prefix
     */
    public String getCodedMessage(Object... args) {
        return String.format("[%s] %s", code, format(args));
    }
}