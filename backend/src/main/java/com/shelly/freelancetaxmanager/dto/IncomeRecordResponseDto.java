package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.shelly.freelancetaxmanager.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record IncomeRecordResponseDto(
    @Schema(description = "Record id", example = "42") Long incomeId,
    @Schema(description = "Id of the client that paid", example = "1") Long incomeSourceId,
    @Schema(description = "Client name, copied for display", example = "Acme Ltd") String incomeSourceName,
    @Schema(description = "Amount received", example = "600.00") BigDecimal amount,
    @Schema(description = "Hours worked. Null for FIXED clients.", example = "8.00") BigDecimal hoursWorked,
    @Schema(description = "Date received", example = "2026-12-01") LocalDate incomeDate,
    @Schema(description = "Free-text note", example = "November invoice") String description,
    @Schema(description = "The client's payment type, copied from the client") PaymentType paymentType,
    @Schema(description = "The client's hourly rate. Null for FIXED clients.", example = "75.00") BigDecimal hourlyRate,
    @Schema(description = "Creation time (server clock)") LocalDateTime createdAt,
    @Schema(description = "Last update time (server clock)") LocalDateTime updatedAt
) {}