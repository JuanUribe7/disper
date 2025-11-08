package co.com.redeban.sqs.listener.constants;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public final class CsvProcessingConstants {
    
    private CsvProcessingConstants() {
        // Utility class - prevent instantiation
    }
    
    // CSV Parsing
    public static final String CSV_DELIMITER = ",";
    public static final String LINE_SEPARATOR_PATTERN = "\\r?\\n";
    public static final int MIN_REQUIRED_LINES = 2; // Header + at least one data row
    
    // Date formatting
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Default values for missing fields
    public static final String DEFAULT_DIGITAL_TOKEN = "CSV_BATCH_TOKEN";
    public static final String DEFAULT_NIT = "CSV_NIT";
    public static final String DEFAULT_CU = "CSV_CU";
    public static final String DEFAULT_CURRENCY = "COP";
    public static final BigDecimal DEFAULT_AMOUNT = BigDecimal.ZERO;
    public static final BigDecimal DEFAULT_TAX_RATE = BigDecimal.ZERO;
    public static final BigDecimal DEFAULT_TIP = BigDecimal.ZERO;
    
    // Prefixes for generated values
    public static final String SERIAL_PREFIX = "CSV_";
    public static final String KEY_PREFIX = "KEY_";
    public static final String REFERENCE_PREFIX = "CSV_REF_";
    
    // Header names (case insensitive matching)
    public static final class Headers {
        public static final String DIGITAL_TOKEN = "digitaltoken";
        public static final String NIT = "nit";
        public static final String CU = "cu";
        public static final String ORIGIN_DATE_TIME = "origindatetime";
        public static final String TOTAL_AMOUNT = "totalamount";
        
        // Recipient headers with alternatives
        public static final String[] SERIAL_HEADERS = {"recipient_serial", "serial"};
        public static final String[] KEY_HEADERS = {"recipient_key", "key"};
        public static final String[] CURRENCY_HEADERS = {"recipient_currency", "currency"};
        public static final String[] AMOUNT_HEADERS = {"recipient_amount", "amount"};
        public static final String[] TAX_RATE_HEADERS = {"recipient_taxrate", "taxrate", "tax_rate"};
        public static final String[] TIP_HEADERS = {"recipient_tip", "tip"};
        
        private Headers() {
            // Utility class - prevent instantiation
        }
    }
    
    // Validation limits
    public static final int MAX_CSV_SIZE_MB = 100; // 100MB limit for CSV files
    public static final int MAX_RECIPIENTS_PER_FILE = 50000; // Reasonable limit per file
    
    // Error messages
    public static final String ERROR_NULL_OR_EMPTY_CONTENT = "CSV content cannot be null or empty";
    public static final String ERROR_INSUFFICIENT_LINES = "CSV must contain at least header and one data row";
    public static final String ERROR_EMPTY_HEADER = "CSV header cannot be empty";
    public static final String ERROR_TOO_MANY_RECIPIENTS = "CSV contains too many recipients (max %d)";
    public static final String ERROR_INVALID_NUMBER_FORMAT = "Invalid number format in line %d, column '%s': '%s'";
}