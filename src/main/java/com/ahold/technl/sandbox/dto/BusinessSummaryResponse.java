package com.ahold.technl.sandbox.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Business summary for yesterday's deliveries")
public record BusinessSummaryResponse(
    @Schema(description = "Total number of deliveries started", example = "3") Integer deliveries,
    @Schema(
            description =
                "Average minutes between delivery starts (null if less than 2 deliveries)",
            example = "240")
        Long averageMinutesBetweenDeliveryStart) {}
