package com.ahold.technl.sandbox.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ahold.technl.sandbox.client.InvoiceClient;
import com.ahold.technl.sandbox.client.dto.CreateInvoiceResponse;
import com.ahold.technl.sandbox.dto.InvoiceResponse;
import com.ahold.technl.sandbox.entity.Delivery;
import com.ahold.technl.sandbox.exception.DeliveryNotFoundException;
import com.ahold.technl.sandbox.exception.InvoiceServiceException;
import com.ahold.technl.sandbox.mapper.InvoiceMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for InvoiceService covering successful and failure scenarios.
 *
 * @author Backend Service Team
 */
@DisplayName("InvoiceService Unit Tests")
class InvoiceServiceTest {

  private DeliveryService deliveryService;
  private InvoiceClient invoiceClient;
  private InvoiceMapper invoiceMapper;
  private InvoiceService invoiceService;

  @BeforeEach
  void setUp() {
    deliveryService = mock(DeliveryService.class);
    invoiceClient = mock(InvoiceClient.class);
    invoiceMapper = mock(InvoiceMapper.class);
    invoiceService = new InvoiceService(deliveryService, invoiceClient, invoiceMapper);
  }

  @Test
  @DisplayName("Should successfully send invoices for valid deliveries")
  void testSendInvoicesSuccess() {
    UUID deliveryId = UUID.randomUUID();
    UUID invoiceId = UUID.randomUUID();

    Delivery delivery = createTestDelivery(deliveryId);
    InvoiceResponse expectedResponse = new InvoiceResponse(deliveryId, invoiceId);

    when(deliveryService.findById(deliveryId)).thenReturn(delivery);
    when(invoiceClient.createInvoice(any())).thenReturn(new CreateInvoiceResponse(invoiceId, true));
    when(invoiceMapper.toResponse(deliveryId, new CreateInvoiceResponse(invoiceId, true)))
        .thenReturn(expectedResponse);

    List<InvoiceResponse> responses = invoiceService.sendInvoices(List.of(deliveryId));

    assertNotNull(responses);
    assertEquals(1, responses.size());
    assertEquals(deliveryId, responses.get(0).deliveryId());
    assertEquals(invoiceId, responses.get(0).invoiceId());
  }

  @Test
  @DisplayName("Should handle missing deliveries gracefully and continue processing")
  void testSendInvoicesWithMissingDelivery() {
    UUID validDeliveryId = UUID.randomUUID();
    UUID missingDeliveryId = UUID.randomUUID();
    UUID invoiceId = UUID.randomUUID();

    Delivery validDelivery = createTestDelivery(validDeliveryId);
    InvoiceResponse expectedResponse = new InvoiceResponse(validDeliveryId, invoiceId);

    when(deliveryService.findById(validDeliveryId)).thenReturn(validDelivery);
    when(deliveryService.findById(missingDeliveryId))
        .thenThrow(new DeliveryNotFoundException(missingDeliveryId));
    when(invoiceClient.createInvoice(any())).thenReturn(new CreateInvoiceResponse(invoiceId, true));
    when(invoiceMapper.toResponse(validDeliveryId, new CreateInvoiceResponse(invoiceId, true)))
        .thenReturn(expectedResponse);

    List<InvoiceResponse> responses =
        invoiceService.sendInvoices(List.of(validDeliveryId, missingDeliveryId));

    assertNotNull(responses);
    assertEquals(1, responses.size());
    assertEquals(validDeliveryId, responses.get(0).deliveryId());
  }

  @Test
  @DisplayName("Should throw exception when no invoices can be processed")
  void testSendInvoicesAllFail() {
    UUID deliveryId1 = UUID.randomUUID();
    UUID deliveryId2 = UUID.randomUUID();

    when(deliveryService.findById(deliveryId1))
        .thenThrow(new DeliveryNotFoundException(deliveryId1));
    when(deliveryService.findById(deliveryId2))
        .thenThrow(new DeliveryNotFoundException(deliveryId2));

    try {
      invoiceService.sendInvoices(List.of(deliveryId1, deliveryId2));
      assertTrue(false, "Should have thrown InvoiceServiceException");
    } catch (InvoiceServiceException e) {
      assertTrue(e.getMessage().contains("No invoices could be successfully processed"));
    }
  }

  /**
   * Helper method to create a test delivery instance.
   *
   * @param id the delivery ID
   * @return a delivery entity
   */
  private Delivery createTestDelivery(UUID id) {
    return Delivery.builder()
        .id(id)
        .vehicleId("AHV-589")
        .address("Stationsstraat 12, 1234 AB Amsterdam")
        .startedAt(Instant.now())
        .status(null)
        .build();
  }
}
