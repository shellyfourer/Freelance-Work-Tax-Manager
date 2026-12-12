package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.shelly.freelancetaxmanager.enums.PaymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record IncomeSourceRequestDto(
    @Schema(description = "Client name", example = "Acme Ltd", maxLength = 255)
    @NotBlank @Size(max = 255) String name,
    @Schema(description = "Free-text note. Known issue: the database column holds 255 characters, so 256 to 500 passes validation but fails with 500.", example = "Web maintenance retainer", maxLength = 500)
    @Size(max = 500) String description,
    @Schema(description = "HOURLY records are checked against hours x rate. FIXED records carry a free amount.")
    @NotNull PaymentType paymentType,
    @Schema(description = "Rate per hour in the user's currency. Required for HOURLY, ignored for FIXED.", example = "75.00")
    @Positive BigDecimal hourlyRate
) {}