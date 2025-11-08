package co.com.redeban.sqs.listener.service;

import co.com.redeban.api.dto.PayoutRecipientRequestDTO;
import co.com.redeban.sqs.listener.constants.CsvProcessingConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CsvProcessingService Tests")
class CsvProcessingServiceTest {

    private CsvProcessingService csvProcessingService;

    @BeforeEach
    void setUp() {
        csvProcessingService = new CsvProcessingService();
    }

    @Test
    @DisplayName("Should successfully parse valid CSV with all fields")
    void shouldParseValidCsvWithAllFields() {
        // Given
        String csvContent = """
            digitaltoken,nit,cu,origindatetime,serial,key,currency,amount,taxrate,tip
            TOKEN123,123456789,CU001,2024-01-15 10:30:00,SER001,KEY001,USD,1000.50,19.5,10.00
            TOKEN123,123456789,CU001,2024-01-15 10:30:00,SER002,KEY002,COP,2000.75,0.0,5.50
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    // Verify main DTO fields
                    assertThat(dto.getDigitalToken()).isEqualTo("TOKEN123");
                    assertThat(dto.getNit()).isEqualTo("123456789");
                    assertThat(dto.getCu()).isEqualTo("CU001");
                    assertThat(dto.getOriginDateTime()).isEqualTo("2024-01-15 10:30:00");
                    assertThat(dto.getSprintNumberOfTransactions()).isEqualTo(2L);
                    assertThat(dto.getTotalAmount()).isEqualByComparingTo("3001.25");

                    // Verify recipients
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);

                    // First recipient
                    PayoutRecipientRequestDTO first = recipients.get(0);
                    assertThat(first.getSerial()).isEqualTo("SER001");
                    assertThat(first.getKey()).isEqualTo("KEY001");
                    assertThat(first.getCurrency()).isEqualTo("USD");
                    assertThat(first.getAmount()).isEqualByComparingTo("1000.50");
                    assertThat(first.getTaxRate()).isEqualByComparingTo("19.5");
                    assertThat(first.getTip()).isEqualByComparingTo("10.00");

                    // Second recipient
                    PayoutRecipientRequestDTO second = recipients.get(1);
                    assertThat(second.getSerial()).isEqualTo("SER002");
                    assertThat(second.getKey()).isEqualTo("KEY002");
                    assertThat(second.getCurrency()).isEqualTo("COP");
                    assertThat(second.getAmount()).isEqualByComparingTo("2000.75");
                    assertThat(second.getTaxRate()).isEqualByComparingTo("0.0");
                    assertThat(second.getTip()).isEqualByComparingTo("5.50");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should apply defaults for missing optional fields")
    void shouldApplyDefaultsForMissingFields() {
        // Given - CSV without optional fields
        String csvContent = """
            serial,key,amount
            SER001,KEY001,1000.00
            SER002,KEY002,2000.00
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    // Verify defaults applied to main DTO
                    assertThat(dto.getDigitalToken()).isEqualTo(CsvProcessingConstants.DEFAULT_DIGITAL_TOKEN);
                    assertThat(dto.getNit()).isEqualTo(CsvProcessingConstants.DEFAULT_NIT);
                    assertThat(dto.getCu()).isEqualTo(CsvProcessingConstants.DEFAULT_CU);

                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);

                    recipients.forEach(recipient -> {
                        assertThat(recipient.getCurrency()).isEqualTo(CsvProcessingConstants.DEFAULT_CURRENCY);
                        assertThat(recipient.getTaxRate()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TAX_RATE);
                        assertThat(recipient.getTip()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TIP);
                    });
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle alternative header names")
    void shouldHandleAlternativeHeaderNames() {
        // Given - Using alternative header names
        String csvContent = """
            recipient_serial,recipient_key,recipient_currency,recipient_amount,recipient_taxrate,recipient_tip
            SER001,KEY001,USD,1000.50,19.5,10.00
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(1);

                    PayoutRecipientRequestDTO recipient = recipients.get(0);
                    assertThat(recipient.getSerial()).isEqualTo("SER001");
                    assertThat(recipient.getKey()).isEqualTo("KEY001");
                    assertThat(recipient.getCurrency()).isEqualTo("USD");
                    assertThat(recipient.getAmount()).isEqualByComparingTo("1000.50");
                    assertThat(recipient.getTaxRate()).isEqualByComparingTo("19.5");
                    assertThat(recipient.getTip()).isEqualByComparingTo("10.00");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle invalid numeric values gracefully")
    void shouldHandleInvalidNumericValues() {
        // Given - CSV with invalid numeric values
        String csvContent = """
            serial,key,amount,taxrate,tip
            SER001,KEY001,invalid_amount,invalid_tax,invalid_tip
            SER002,KEY002,1000.50,19.5,10.00
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);

                    // First recipient with invalid values should use defaults
                    PayoutRecipientRequestDTO first = recipients.get(0);
                    assertThat(first.getSerial()).isEqualTo("SER001");
                    assertThat(first.getAmount()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_AMOUNT);
                    assertThat(first.getTaxRate()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TAX_RATE);
                    assertThat(first.getTip()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TIP);

                    // Second recipient should have valid values
                    PayoutRecipientRequestDTO second = recipients.get(1);
                    assertThat(second.getAmount()).isEqualByComparingTo("1000.50");
                    assertThat(second.getTaxRate()).isEqualByComparingTo("19.5");
                    assertThat(second.getTip()).isEqualByComparingTo("10.00");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle empty values in CSV")
    void shouldHandleEmptyValues() {
        // Given - CSV with empty values
        String csvContent = """
            serial,key,currency,amount,taxrate,tip
            ,KEY001,USD,1000.50,,
            SER002,,COP,2000.75,19.5,10.00
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);

                    // First recipient with empty serial should get generated one
                    PayoutRecipientRequestDTO first = recipients.get(0);
                    assertThat(first.getSerial()).startsWith(CsvProcessingConstants.SERIAL_PREFIX);
                    assertThat(first.getKey()).isEqualTo("KEY001");
                    assertThat(first.getTaxRate()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TAX_RATE);
                    assertThat(first.getTip()).isEqualByComparingTo(CsvProcessingConstants.DEFAULT_TIP);

                    // Second recipient with empty key should get generated one
                    PayoutRecipientRequestDTO second = recipients.get(1);
                    assertThat(second.getSerial()).isEqualTo("SER002");
                    assertThat(second.getKey()).startsWith(CsvProcessingConstants.KEY_PREFIX);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should skip empty lines in CSV")
    void shouldSkipEmptyLines() {
        // Given - CSV with empty lines
        String csvContent = """
            serial,key,amount
            SER001,KEY001,1000.00
            
            SER002,KEY002,2000.00
            
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);
                    assertThat(recipients.get(0).getSerial()).isEqualTo("SER001");
                    assertThat(recipients.get(1).getSerial()).isEqualTo("SER002");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle Windows line endings (CRLF)")
    void shouldHandleWindowsLineEndings() {
        // Given - CSV with Windows line endings
        String csvContent = "serial,key,amount\r\nSER001,KEY001,1000.00\r\nSER002,KEY002,2000.00\r\n";

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);
                    assertThat(recipients.get(0).getSerial()).isEqualTo("SER001");
                    assertThat(recipients.get(1).getSerial()).isEqualTo("SER002");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should fail with null CSV content")
    void shouldFailWithNullCsvContent() {
        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(null))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals(CsvProcessingConstants.ERROR_NULL_OR_EMPTY_CONTENT))
                .verify();
    }

    @Test
    @DisplayName("Should fail with empty CSV content")
    void shouldFailWithEmptyCsvContent() {
        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(""))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals(CsvProcessingConstants.ERROR_NULL_OR_EMPTY_CONTENT))
                .verify();
    }

    @Test
    @DisplayName("Should fail with only header line")
    void shouldFailWithOnlyHeaderLine() {
        // Given - CSV with only header
        String csvContent = "serial,key,amount";

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals(CsvProcessingConstants.ERROR_INSUFFICIENT_LINES))
                .verify();
    }

    @Test
    @DisplayName("Should fail with empty header line")
    void shouldFailWithEmptyHeaderLine() {
        // Given - CSV with empty header
        String csvContent = "\nSER001,KEY001,1000.00";

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals(CsvProcessingConstants.ERROR_EMPTY_HEADER))
                .verify();
    }

    @Test
    @DisplayName("Should calculate total amount correctly")
    void shouldCalculateTotalAmountCorrectly() {
        // Given
        String csvContent = """
            serial,key,amount
            SER001,KEY001,1000.50
            SER002,KEY002,2000.25
            SER003,KEY003,500.75
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    BigDecimal expectedTotal = new BigDecimal("1000.50")
                            .add(new BigDecimal("2000.25"))
                            .add(new BigDecimal("500.75"));
                    
                    assertThat(dto.getTotalAmount()).isEqualByComparingTo(expectedTotal);
                    assertThat(dto.getTotalAmount()).isEqualByComparingTo("3501.50");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle case insensitive headers")
    void shouldHandleCaseInsensitiveHeaders() {
        // Given - Mixed case headers
        String csvContent = """
            SERIAL,Key,AmOuNt,CURRENCY
            SER001,KEY001,1000.50,USD
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(1);

                    PayoutRecipientRequestDTO recipient = recipients.get(0);
                    assertThat(recipient.getSerial()).isEqualTo("SER001");
                    assertThat(recipient.getKey()).isEqualTo("KEY001");
                    assertThat(recipient.getAmount()).isEqualByComparingTo("1000.50");
                    assertThat(recipient.getCurrency()).isEqualTo("USD");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should generate unique IDs for missing serials and keys")
    void shouldGenerateUniqueIdsForMissingFields() {
        // Given - CSV without serials and keys
        String csvContent = """
            amount
            1000.00
            2000.00
            """;

        // When & Then
        StepVerifier.create(csvProcessingService.parseCsvToDto(csvContent))
                .assertNext(dto -> {
                    List<PayoutRecipientRequestDTO> recipients = dto.getRecipients();
                    assertThat(recipients).hasSize(2);

                    // All generated serials should be unique and start with correct prefix
                    assertThat(recipients.get(0).getSerial()).startsWith(CsvProcessingConstants.SERIAL_PREFIX);
                    assertThat(recipients.get(1).getSerial()).startsWith(CsvProcessingConstants.SERIAL_PREFIX);
                    assertThat(recipients.get(0).getSerial()).isNotEqualTo(recipients.get(1).getSerial());

                    // All generated keys should be unique and start with correct prefix
                    assertThat(recipients.get(0).getKey()).startsWith(CsvProcessingConstants.KEY_PREFIX);
                    assertThat(recipients.get(1).getKey()).startsWith(CsvProcessingConstants.KEY_PREFIX);
                    assertThat(recipients.get(0).getKey()).isNotEqualTo(recipients.get(1).getKey());
                })
                .verifyComplete();
    }
}