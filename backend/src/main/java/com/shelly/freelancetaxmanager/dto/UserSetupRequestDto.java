package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record UserSetupRequestDto(
        @Schema(description = "2-letter country code", example = "LT")
        @NotBlank String country,
        @Schema(description = "3-letter currency code. The database column holds 3 characters.", example = "EUR")
        @NotBlank String currency
) {}