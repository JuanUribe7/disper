package co.com.redeban.sqs.listener.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SQSConstants {
    
    // ========== SQS MESSAGE FIELDS ==========
    public static final String FIELD_RECORDS = "Records";
    public static final String FIELD_S3 = "s3";
    public static final String FIELD_BUCKET = "bucket";
    public static final String FIELD_OBJECT = "object";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_KEY = "key";
    
    // ========== ERROR MESSAGES ==========
    public static final String ERR_MSG_NULL_EMPTY = "Message or message body cannot be null or empty";
    public static final String ERR_RECORDS_EMPTY = "Records array is empty in S3 event";
    public static final String ERR_INVALID_S3_STRUCTURE = "Invalid S3 record structure - missing s3 property";
    public static final String ERR_MISSING_BUCKET_OBJECT = "Missing bucket or object in S3 event";
    public static final String ERR_MISSING_BUCKET_NAME = "Missing bucket name in S3 event";
    public static final String ERR_MISSING_OBJECT_KEY = "Missing object key in S3 event";
    
    // ========== FILE PROCESSING ==========
    public static final String CSV_FILE_EXTENSION = ".csv";
    public static final String SUPPORTED_FILE_TYPE = "text/csv";
    public static final String DEFAULT_CHARSET = "UTF-8";
    
    // ========== CSV HEADERS ==========
    public static final String CSV_HEADER_SERIAL = "serial";
    public static final String CSV_HEADER_KEY = "key";
    public static final String CSV_HEADER_AMOUNT = "amount";
    public static final String CSV_HEADER_TAX_RATE = "taxRate";
    public static final String CSV_HEADER_CURRENCY = "currency";
    public static final String CSV_HEADER_TIP = "tip";
    
    // ========== PROCESSING LIMITS ==========
    public static final int MAX_FILE_SIZE_MB = 50;
    public static final int MAX_RECORDS_PER_FILE = 10000;
    public static final int BATCH_SIZE = 100;
}