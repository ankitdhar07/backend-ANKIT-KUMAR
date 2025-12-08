package com.ahold.technl.sandbox.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ahold.technl.sandbox.dto.InvoiceRequest;
import com.ahold.technl.sandbox.dto.InvoiceResponse;
import com.ahold.technl.sandbox.service.InvoiceService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;


class InvoiceControllerTest {

  @Test
  void sendInvoicesShouldReturnResponsesWhenServiceSucceedsTest() {
    UUID deliveryId = UUID.randomUUID();
    UUID invoiceId = UUID.randomUUID();
    InvoiceResponse resp = new InvoiceResponse(deliveryId, invoiceId);

    InvoiceService stubService =
        new InvoiceService(null, null, null) {
          @Override
          public List<InvoiceResponse> sendInvoices(List<UUID> deliveryIds) {
            return List.of(resp);
          }
        };

    InvoiceController controller = new InvoiceController(stubService);

    var payload = new InvoiceRequest(List.of(deliveryId));
    var responseEntity = controller.sendInvoices(payload);

    assertNotNull(responseEntity);
    assertEquals(200, responseEntity.getStatusCode().value());
    var body = responseEntity.getBody();
    assertNotNull(body);
    assertEquals(1, body.size());
    assertEquals(deliveryId, body.get(0).deliveryId());
    assertEquals(invoiceId, body.get(0).invoiceId());
  }

  @Test
  void sendInvoicesShouldPropagateServiceExceptionTest() {
    InvoiceService stubService =
        new InvoiceService(null, null, null) {
          @Override
          public List<InvoiceResponse> sendInvoices(List<UUID> deliveryIds) {
            throw new RuntimeException("third-party failure");
          }
        };

    InvoiceController controller = new InvoiceController(stubService);

    var payload = new InvoiceRequest(List.of(UUID.randomUUID()));

    assertThrows(RuntimeException.class, () -> controller.sendInvoices(payload));
  }
}
