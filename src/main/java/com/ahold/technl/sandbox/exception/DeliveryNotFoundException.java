package com.ahold.technl.sandbox.exception;

import java.util.UUID;

public class DeliveryNotFoundException extends RuntimeException {
  public DeliveryNotFoundException(UUID deliveryId) {
    super("Delivery not found with ID: %s".formatted(deliveryId));
  }

  public DeliveryNotFoundException(String message) {
    super(message);
  }
}
