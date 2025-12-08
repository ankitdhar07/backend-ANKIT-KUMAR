package com.ahold.technl.sandbox.dto;

import com.ahold.technl.sandbox.entity.DeliveryStatus;
import com.ahold.technl.sandbox.validation.ValidDeliveryStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@ValidDeliveryStatus
@Schema(description = "Request to create a new delivery")
public record CreateDeliveryRequest(
    /*
     * Constraints adapted for common Dutch license plate formats (kenteken).
     * The plates use various formats like AA-99-99, 99-AA-99, 99-AAA-9, etc.,
     * with hyphens often used for readability but not part of the core identifier
     * in RDW systems.
     * Letters C, Q, M, W are not used, and some combinations are banned (e.g., SS,
     * SD, NSB).
     */
    @NotBlank(message = "Vehicle registration number (kenteken) is required")
        @Size(
            min = 6,
            max = 8,
            message = "Vehicle ID must be between 6 and 8 characters (hyphens optional)")
        /*
         * This regex covers many common Dutch formats without
         * hyphens, allowing for variations in number/letter placement.
         */
        // Allow optional hyphens for readability (e.g. AHV-589). Length still 6-8 characters.
        @Pattern(
            regexp = "^[A-Z0-9-]{6,8}$",
            message =
                "Invalid Dutch registration number format. Use letters, digits and optional hyphens; length 6-8.")
        @Schema(
            description =
                "Dutch vehicle registration number (kenteken) in a standard format (e.g., AHV-589, AHV589, 21GBB1)",
            example = "AHV-589")
        String vehicleId,
    @NotBlank(message = "Address is required")
        @Size(min = 1, max = 500, message = "Address must be between 1 and 500 characters")
        @Schema(
            description =
                "Dutch delivery address format: Street name and House number, Postal Code and City (e.g., Stationsstraat 12, 1234 AB Amsterdam)",
            example = "Stationsstraat 12, 1234 AB Amsterdam")
        String address,
    @NotNull(message = "Started at timestamp is required")
        @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            timezone = "Europe/Amsterdam")
        @Schema(
            description = "Timestamp when delivery started",
            example = "2023-10-09T16:30:00.000+02:00")
        Instant startedAt,
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            timezone = "Europe/Amsterdam")
        @Schema(
            description = "Timestamp when delivery finished (required for DELIVERED status)",
            example = "2023-10-09T16:30:00.000+02:00")
        Instant finishedAt,
    @NotNull(message = "Status is required")
        @Schema(description = "Current delivery status", example = "IN_PROGRESS")
        DeliveryStatus status) {}
