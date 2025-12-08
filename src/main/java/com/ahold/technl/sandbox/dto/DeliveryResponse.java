package com.ahold.technl.sandbox.dto;

import com.ahold.technl.sandbox.entity.DeliveryStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for delivery information.
 *
 * <p>This record represents a delivery entity in the API response layer with comprehensive
 * documentation and JSON formatting for consistency across API endpoints.
 */
@Schema(description = "Delivery information response (Netherlands specific)")
public record DeliveryResponse(
    @Schema(description = "Unique delivery identifier", example = "69201507-0ae4-4c56-ac2d-75fbe27efad8")
        UUID id,
    @Schema(
        description =
            "Dutch vehicle registration number (kenteken) in a standard format (e.g., AHV589, 21GBB1)",
        example = "AHV589")
        String vehicleId,
    @Schema(
        description =
            "Dutch delivery address format: Street name and House number, Postal Code and City (e.g., Stationsstraat 12, 1234 AB Amsterdam)",
        example = "Stationsstraat 12, 1234 AB Amsterdam")
        String address,
    @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        timezone = "Europe/Amsterdam")
        @Schema(description = "Delivery start timestamp", example = "2023-10-09T16:30:00.000+02:00")
        Instant startedAt,
    @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        timezone = "Europe/Amsterdam")
        @Schema(description = "Delivery finish timestamp", example = "2023-10-09T16:30:00.000+02:00")
        Instant finishedAt,
    @Schema(description = "Delivery status", example = "IN_PROGRESS") DeliveryStatus status) {
  // Response records do not require validation annotations
}
