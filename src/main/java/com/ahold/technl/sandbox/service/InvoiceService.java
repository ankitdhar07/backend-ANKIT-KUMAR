package com.ahold.technl.sandbox.service;

import com.ahold.technl.sandbox.client.InvoiceClient;
import com.ahold.technl.sandbox.client.dto.CreateInvoiceRequest;
import com.ahold.technl.sandbox.client.dto.CreateInvoiceResponse;
import com.ahold.technl.sandbox.dto.InvoiceResponse;
import com.ahold.technl.sandbox.entity.Delivery;
import com.ahold.technl.sandbox.exception.InvoiceServiceException;
import com.ahold.technl.sandbox.mapper.InvoiceMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing invoice operations across multiple deliveries.
 *
 * <p>This service handles the business logic for sending invoices to the third-party invoice
 * service with resilience and error handling. It supports parallel processing using virtual
 * threads for optimal performance on I/O-bound operations.
 *
 * @author Backend Service Team
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

  private final DeliveryService deliveryService;
  private final InvoiceClient invoiceClient;
  private final InvoiceMapper invoiceMapper;

  /**
   * Sends invoices for multiple deliveries with graceful error handling.
   *
   * <p>This method processes each delivery independently, allowing partial success when some
   * deliveries cannot be found or when invoice generation fails. It leverages virtual threads for
   * concurrent processing without blocking.
   *
   * <p><strong>Processing Model:</strong>
   * <ul>
   *   <li>Each delivery is validated independently
   *   <li>If a delivery is not found, it is skipped with a warning log
   *   <li>Successful invoices are collected in the response
   *   <li>Failed invoices are tracked but do not halt processing
   * </ul>
   *
   * @param deliveryIds list of delivery identifiers to process
   * @return list of successfully created invoices (may be partial)
   * @throws InvoiceServiceException if no invoices could be processed or if processing fails
   *     critically
   */
  @Transactional(readOnly = true)
  public List<InvoiceResponse> sendInvoices(List<UUID> deliveryIds) {
    log.info("Processing {} invoice requests using virtual threads", deliveryIds.size());

    List<CompletableFuture<Optional<InvoiceResponse>>> futures = new ArrayList<>();

    for (UUID deliveryId : deliveryIds) {
      futures.add(processInvoiceForDelivery(deliveryId));
    }

    return collectResults(futures, deliveryIds.size());
  }

  /**
   * Processes a single delivery for invoice generation asynchronously.
   *
   * <p>This method safely handles cases where deliveries are not found by returning an empty
   * optional rather than propagating the exception. This allows other deliveries to continue
   * processing.
   *
   * @param deliveryId the delivery identifier
   * @return a future containing an optional invoice response
   */
  @Async
  public CompletableFuture<Optional<InvoiceResponse>> processInvoiceForDelivery(UUID deliveryId) {
    try {
      Optional<Delivery> delivery = findDeliveryIfExists(deliveryId);

      if (delivery.isEmpty()) {
        log.warn("Delivery not found: {}. Skipping invoice generation for this delivery.", deliveryId);
        return CompletableFuture.completedFuture(Optional.empty());
      }

      return sendInvoiceForDelivery(delivery.get());
    } catch (Exception e) {
      log.error("Error processing invoice for delivery {}: {}", deliveryId, e.getMessage(), e);
      return CompletableFuture.completedFuture(Optional.empty());
    }
  }

  /**
   * Attempts to find a delivery by ID, returning an empty optional if not found.
   *
   * @param deliveryId the delivery identifier
   * @return optional containing delivery if found, empty otherwise
   */
  private Optional<Delivery> findDeliveryIfExists(UUID deliveryId) {
    try {
      return Optional.of(deliveryService.findById(deliveryId));
    } catch (Exception e) {
      return Optional.empty();
    }
  }

  /**
   * Sends an invoice for a specific delivery asynchronously.
   *
   * @param delivery the delivery entity
   * @return a future containing an optional invoice response
   */
  @Async
  public CompletableFuture<Optional<InvoiceResponse>> sendInvoiceForDelivery(Delivery delivery) {
    try {
      log.debug("Sending invoice for delivery: {}", delivery.getId());

      CreateInvoiceRequest request =
          new CreateInvoiceRequest(delivery.getId(), delivery.getAddress());
      CreateInvoiceResponse response = invoiceClient.createInvoice(request);

      log.debug("Invoice sent for delivery {}: invoice ID {}", delivery.getId(), response.id());
      return CompletableFuture.completedFuture(
          Optional.of(invoiceMapper.toResponse(delivery.getId(), response)));
    } catch (Exception e) {
      log.error("Failed to send invoice for delivery {}: {}", delivery.getId(), e.getMessage(), e);
      return CompletableFuture.completedFuture(Optional.empty());
    }
  }

  /**
   * Collects results from all async invoice processing tasks.
   *
   * <p>This method filters out empty optionals (failed or skipped deliveries) and validates that
   * at least some invoices were successfully processed.
   *
   * @param futures list of futures containing optional invoice responses
   * @param totalRequests total number of requests processed
   * @return list of successfully created invoices
   * @throws InvoiceServiceException if no invoices could be successfully processed
   */
  private List<InvoiceResponse> collectResults(
      List<CompletableFuture<Optional<InvoiceResponse>>> futures, int totalRequests) {
    List<InvoiceResponse> results = new ArrayList<>();

    for (int i = 0; i < futures.size(); i++) {
      try {
        Optional<InvoiceResponse> response = futures.get(i).join();
        response.ifPresent(results::add);
      } catch (Exception e) {
        log.error("Error collecting result for invoice {}: {}", i + 1, e.getMessage(), e);
      }
    }

    if (results.isEmpty()) {
      String errorMsg =
          String.format(
              "No invoices could be successfully processed. Attempted: %d, Successful: 0",
              totalRequests);
      log.error(errorMsg);
      throw new InvoiceServiceException(errorMsg);
    }

    log.info(
        "Successfully processed {} out of {} invoices",
        results.size(),
        totalRequests);
    return results;
  }
}
