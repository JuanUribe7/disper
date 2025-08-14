package co.com.redeban.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DisbursementValidateRequestDTO {
  @NotBlank(message = "key is required")
  private String key;
  @NotBlank(message = "sourceAccount is required")
  private String sourceAccount;
  @NotBlank(message = "destinationAccount is required")
  private String destinationAccount;
  @NotNull
  @Positive
  private BigDecimal amount;
}
