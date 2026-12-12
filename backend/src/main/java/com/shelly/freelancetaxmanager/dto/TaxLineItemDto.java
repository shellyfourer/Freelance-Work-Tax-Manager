package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

// One row in the tax breakdown — name, rate, and computed amount.

// Example JSON: { "name": "Income Tax (GPM)", "rate": 0.15, "amount": 9000.00 }
public record TaxLineItemDto(
        @Schema(description = "Tax name", example = "Income Tax (GPM)") String name,
        @Schema(description = "Rate as a fraction (0.15 = 15%). For GPM this is the effective rate.", example = "0.15") BigDecimal rate,
        @Schema(description = "Tax amount", example = "9000.00") BigDecimal amount
) {}


