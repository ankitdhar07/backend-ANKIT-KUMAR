package com.ahold.technl.sandbox.client.dto;

import java.util.UUID;

/** Response returned by the external invoice service after creation. */
public record CreateInvoiceResponse(UUID id, Boolean sent) {}
