package com.ahold.technl.sandbox.client;

import com.ahold.technl.sandbox.client.dto.CreateInvoiceRequest;
import com.ahold.technl.sandbox.client.dto.CreateInvoiceResponse;
import com.ahold.technl.sandbox.exception.InvoiceServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceClient {

  private final WebClient invoiceWebClient;

  /**
   * Posts invoice creation requests to the external invoice service with retry and circuit breaker
   * protections.
   */

  @Retry(name = "invoice-service")
  @CircuitBreaker(name = "invoice-service", fallbackMethod = "invoiceFallback")
  public CreateInvoiceResponse createInvoice(CreateInvoiceRequest request) {
    log.debug("Sending invoice request for delivery: {}", request.deliveryId());

    try {
      return invoiceWebClient
          .post()
          .uri("/v1/invoices")
          .bodyValue(request)
          .retrieve()
          .bodyToMono(CreateInvoiceResponse.class)
          .block();
    } catch (Exception e) {
      log.error("Failed to create invoice for delivery {}", request.deliveryId(), e);
      throw new InvoiceServiceException("Invoice service failed: " + e.getMessage(), e);
    }
  }

  /** Fallback invoked by Resilience4j when the invoice service is unavailable. */
  @SuppressWarnings("unused") // used by Resilience4j
  private CreateInvoiceResponse invoiceFallback(CreateInvoiceRequest request, Exception ex) {
    log.warn(
        "Circuit breaker triggered for delivery {}. Service unavailable: {}",
        request.deliveryId(),
        ex.getMessage());
    throw new InvoiceServiceException(
        "Invoice service circuit breaker open for delivery " + request.deliveryId(), ex);
  }
}
