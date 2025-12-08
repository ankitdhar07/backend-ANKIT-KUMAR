package com.ahold.technl.sandbox.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Invoice creation response")
public record InvoiceResponse(
    @Schema(description = "Delivery Identifier", example = "7167fc04-0625-49fc-98a9-8785a4a32b60")
        UUID deliveryId,
    @Schema(
            description = "Created Invoice Identifier",
            example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
        UUID invoiceId) {}
