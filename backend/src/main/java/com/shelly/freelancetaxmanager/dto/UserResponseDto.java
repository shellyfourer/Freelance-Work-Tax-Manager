package com.shelly.freelancetaxmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponseDto(
        @Schema(description = "Local user id", example = "1") Long userId,
        @Schema(description = "Name from the Google account", example = "Jane Doe") String name,
        @Schema(description = "Email from the Google account", example = "jane@example.com") String email,
        @Schema(description = "2-letter country code. Empty string until onboarding.", example = "LT") String country,
        @Schema(description = "3-letter currency code. Empty string until onboarding.", example = "EUR") String currency,
        @Schema(description = "True once both country and currency are set") boolean setupComplete
) {}