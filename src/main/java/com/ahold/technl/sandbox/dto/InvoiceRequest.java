package com.ahold.technl.sandbox.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

@Schema(description = "Request to send invoices for deliveries")
public record InvoiceRequest(
    @NotEmpty(message = "Delivery IDs list cannot be empty")
        @Size(min = 1, max = 100, message = "Can process between 1 and 100 deliveries at once")
        @Schema(
            description = "List of delivery IDs to invoice",
            example = "[\"7167fc04-0625-49fc-98a9-8785a4a32b60\"]")
        List<UUID> deliveryIds) {}
