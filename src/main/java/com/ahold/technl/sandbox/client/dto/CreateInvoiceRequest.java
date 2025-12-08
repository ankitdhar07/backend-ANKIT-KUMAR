package com.ahold.technl.sandbox.client.dto;

import java.util.UUID;

public record CreateInvoiceRequest(UUID deliveryId, String address) {}
