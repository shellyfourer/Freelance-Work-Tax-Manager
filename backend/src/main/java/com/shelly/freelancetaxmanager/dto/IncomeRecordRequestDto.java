package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IncomeRecordRequestDto(
    @Schema(description = "Amount received. For an HOURLY client it must equal hoursWorked x hourlyRate (tolerance 0.01).", example = "600.00")
    @NotNull @Positive BigDecimal amount,
    @Schema(description = "Date the income was received (ISO 8601).", example = "2026-12-01")
    @NotNull LocalDate incomeDate,
    @Schema(description = "Free-text note. Known issue: the database column holds 255 characters, so 256 to 500 passes validation but fails with 500.", example = "November invoice", maxLength = 500)
    @Size(max = 500, message = "Description must not exceed 500 characters") String description,
    @Schema(description = "Hours worked. Required for HOURLY clients, ignored for FIXED.", example = "8.00")
    @Positive BigDecimal hoursWorked,
    @Schema(description = "Id of the client (income source) that paid this. Must belong to the current user.", example = "1")
    @NotNull Long incomeSourceId
) {}