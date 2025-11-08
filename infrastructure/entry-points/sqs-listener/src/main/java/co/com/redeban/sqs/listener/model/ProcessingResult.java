package co.com.redeban.sqs.listener.model;

import co.com.redeban.api.dto.PayoutRecipientRequestDTO;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class ProcessingResult {
    private final int lineNumber;
    private final String originalLine;
    private final PayoutRecipientRequestDTO recipient;
    private final boolean valid;
    @Builder.Default
    private final List<String> warnings = new ArrayList<>();
    @Builder.Default
    private final List<String> errors = new ArrayList<>();
    
    public static ProcessingResult success(int lineNumber, String originalLine, 
                                         PayoutRecipientRequestDTO recipient) {
        return ProcessingResult.builder()
                .lineNumber(lineNumber)
                .originalLine(originalLine)
                .recipient(recipient)
                .valid(true)
                .build();
    }
    
    public static ProcessingResult failure(int lineNumber, String originalLine, String error) {
        return ProcessingResult.builder()
                .lineNumber(lineNumber)
                .originalLine(originalLine)
                .valid(false)
                .errors(List.of(error))
                .build();
    }
    
    public ProcessingResult addWarning(String warning) {
        this.warnings.add(warning);
        return this;
    }
    
    public ProcessingResult addError(String error) {
        this.errors.add(error);
        return this;
    }
    
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    
    public String getErrorSummary() {
        return String.join("; ", errors);
    }
    
    public String getWarningSummary() {
        return String.join("; ", warnings);
    }
}