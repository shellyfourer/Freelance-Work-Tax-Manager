package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.shelly.freelancetaxmanager.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IncomeSourceResponseDto(
    @Schema(description = "Client id", example = "1") Long sourceId,
    @Schema(description = "Client name", example = "Acme Ltd") String name,
    @Schema(description = "Free-text note", example = "Web maintenance retainer") String description,
    @Schema(description = "HOURLY or FIXED") PaymentType paymentType,
    @Schema(description = "Rate per hour. Null for FIXED clients.", example = "75.00") BigDecimal hourlyRate,
    @Schema(description = "Creation time (server clock)") LocalDateTime createdAt,
    @Schema(description = "Last update time (server clock)") LocalDateTime updatedAt
) {}