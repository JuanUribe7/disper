package co.com.redeban.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DisbursementValidateRequestDTO {
  @NotBlank(message = "digitalToken is required")
  private String digitalToken;
  @NotBlank(message = "nit is required")
  private String nit;
  @NotBlank(message = "mid is required")
  private String mid;
  @NotBlank(message = "originDateTime is required")
  private String originDateTime;
  @NotNull
  private String dispersionDateTime;
  @NotNull
  private String dispersionReference;
  @NotNull
  private Long sprintNumberOfTransactions;
  @NotNull(message = "totalAmount is required")
  @Positive(message = "totalAmount must be positive")
  private BigDecimal totalAmount;
  @NotEmpty(message = "recipients is required")
  private List<DisbursementRecipientRequestDTO> recipients;
}
