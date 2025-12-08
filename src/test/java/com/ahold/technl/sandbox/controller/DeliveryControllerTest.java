package com.ahold.technl.sandbox.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.dto.DeliveryResponse;
import com.ahold.technl.sandbox.entity.DeliveryStatus;
import com.ahold.technl.sandbox.service.DeliveryService;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Lightweight unit tests for DeliveryController. Uses a small hand-written stub for DeliveryService
 * to keep tests simple and free of Spring test wiring or Mockito.
 */
class DeliveryControllerTest {

  @Test
  void createDeliveryShouldReturnCreatedWhenRequestIsValidTest() {
    UUID id = UUID.randomUUID();
    DeliveryResponse resp =
        new DeliveryResponse(
            id, "AHV123", "1 Main St", Instant.now(), null, new DeliveryStatus.InProgress());

    // Simple stub implementation - native Java, no Mockito
    DeliveryService stubService =
        new DeliveryService(null, null) {
          @Override
          public DeliveryResponse createDelivery(CreateDeliveryRequest request) {
            return resp;
          }
        };

    DeliveryController controller = new DeliveryController(stubService);

    CreateDeliveryRequest req =
        new CreateDeliveryRequest(
            "AHV123", "1 Main St", Instant.now(), null, new DeliveryStatus.InProgress());

    var responseEntity = controller.createDelivery(req);

    assertEquals(201, responseEntity.getStatusCode().value());
    assertNotNull(responseEntity.getBody());
    assertEquals(id, responseEntity.getBody().id());
  }

  @Test
  void createDeliveryShouldPropagateServiceExceptionTest() {
    DeliveryService stubService =
        new DeliveryService(null, null) {
          @Override
          public DeliveryResponse createDelivery(CreateDeliveryRequest request) {
            throw new IllegalArgumentException("invalid");
          }
        };

    DeliveryController controller = new DeliveryController(stubService);

    CreateDeliveryRequest req =
        new CreateDeliveryRequest(
            "AHV123", "1 Main St", Instant.now(), null, new DeliveryStatus.InProgress());

    assertThrows(IllegalArgumentException.class, () -> controller.createDelivery(req));
  }
}
