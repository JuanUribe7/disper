package co.com.redeban.usecase.payer.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ValidationConstants {
    
    // ========== FIELD NAMES ==========
    public static final String FIELD_SERIAL = "serial";
    public static final String FIELD_KEY = "key";
    public static final String FIELD_AMOUNT = "amount";
    public static final String FIELD_TAX_RATE = "taxRate";
    public static final String FIELD_CURRENCY = "currency";
    public static final String FIELD_TIP = "tip";
    public static final String FIELD_NIT = "nit";
    public static final String FIELD_DIGITAL_TOKEN = "digitalToken";
    public static final String FIELD_CU = "cu";
    public static final String FIELD_TOTAL_AMOUNT = "totalAmount";
    public static final String FIELD_RECIPIENTS = "recipients";

    // ========== VALIDATION ERROR CODES ==========
    public static final String ERR_SERIAL_REQUIRED = "SERIAL_REQUIRED";
    public static final String ERR_SERIAL_INVALID = "SERIAL_INVALID";
    public static final String ERR_KEY_REQUIRED = "KEY_REQUIRED";
    public static final String ERR_KEY_INVALID = "KEY_INVALID";
    public static final String ERR_AMOUNT_REQUIRED = "AMOUNT_REQUIRED";
    public static final String ERR_AMOUNT_INVALID = "AMOUNT_INVALID";
    public static final String ERR_AMOUNT_ZERO_OR_NEGATIVE = "AMOUNT_ZERO_OR_NEGATIVE";
    public static final String ERR_TAX_RATE_INVALID = "TAX_RATE_INVALID";
    public static final String ERR_CURRENCY_INVALID = "CURRENCY_INVALID";
    public static final String ERR_TIP_INVALID = "TIP_INVALID";
    
    // ========== BUSINESS VALIDATION ERROR CODES ==========
    public static final String ERR_CU_MISMATCH = "CU_MISMATCH";
    public static final String ERR_TOTAL_AMOUNT_MISMATCH = "AMOUNT_MISMATCH";
    public static final String ERR_RECIPIENTS_EMPTY = "RECIPIENTS_EMPTY";
    public static final String ERR_RECIPIENTS_NULL = "RECIPIENTS_NULL";
    
    // ========== VALIDATION MESSAGES ==========
    public static final String MSG_SERIAL_REQUIRED = "Serial is required and cannot be empty";
    public static final String MSG_SERIAL_INVALID = "Serial format is invalid";
    public static final String MSG_KEY_REQUIRED = "Key is required and cannot be empty";
    public static final String MSG_KEY_INVALID = "Key format is invalid";
    public static final String MSG_AMOUNT_REQUIRED = "Amount is required";
    public static final String MSG_AMOUNT_INVALID = "Amount must be a valid number";
    public static final String MSG_AMOUNT_ZERO_OR_NEGATIVE = "Amount must be greater than zero";
    public static final String MSG_TAX_RATE_INVALID = "Tax rate must be a valid positive number";
    public static final String MSG_CURRENCY_INVALID = "Currency format is invalid";
    public static final String MSG_TIP_INVALID = "Tip must be a valid number";
    public static final String MSG_CU_MISMATCH = "El CU del desembolso no coincide con el CU de la cuenta del dispersor.";
    public static final String MSG_TOTAL_AMOUNT_MISMATCH = "El monto total del desembolso no coincide con la suma de los montos de los destinatarios.";
    public static final String MSG_RECIPIENTS_EMPTY = "Recipients list cannot be empty";
    public static final String MSG_RECIPIENTS_NULL = "Recipients list cannot be null";
    
    // ========== REGEX PATTERNS ==========
    public static final String PATTERN_SERIAL = "^[A-Za-z0-9]{1,20}$";
    public static final String PATTERN_KEY = "^@[A-Za-z0-9._-]{1,50}$";
    public static final String PATTERN_CURRENCY = "^[A-Z]{3}$";
    public static final String PATTERN_NIT = "^[0-9]{8,15}$";
    
    // ========== NUMERIC LIMITS ==========
    public static final String MIN_AMOUNT = "0.01";
    public static final String MAX_AMOUNT = "999999999.99";
    public static final String MIN_TAX_RATE = "0.0";
    public static final String MAX_TAX_RATE = "100.0";
    public static final int MAX_RECIPIENTS = 1000;
    public static final int MIN_RECIPIENTS = 1;
}