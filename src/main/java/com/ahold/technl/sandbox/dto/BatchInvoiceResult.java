package com.ahold.technl.sandbox.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Aggregated result for a batch invoice operation. Contains the list of successful invoice
 * responses and a map of failures by delivery id.
 */
public record BatchInvoiceResult(List<InvoiceResponse> successes, Map<UUID, String> failures) {}
