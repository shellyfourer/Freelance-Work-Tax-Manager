package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

//what the backend sends back to the client as JSON.
//
// Example JSON output:
// {
//   "grossIncome": 60000.00,
//   "netIncome": 41688.00,
//   "totalTax": 18312.00,
//   "lineItems": [ ... ]
// }
public record TaxCalculationResponseDto(
        @Schema(description = "Income before tax, as sent", example = "60000.00") BigDecimal grossIncome,
        @Schema(description = "Gross minus total tax", example = "41688.00") BigDecimal netIncome,
        @Schema(description = "Sum of all line items", example = "18312.00") BigDecimal totalTax,     // sum of all line items
        @Schema(description = "One entry per tax type") List<TaxLineItemDto> lineItems  // one entry per tax type
) {}
