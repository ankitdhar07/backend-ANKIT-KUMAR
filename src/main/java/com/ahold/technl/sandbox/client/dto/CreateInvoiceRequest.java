package com.ahold.technl.sandbox.client.dto;

import java.util.UUID;

/** Minimal request payload sent to the external invoice service. */
public record CreateInvoiceRequest(UUID deliveryId, String address) {}
