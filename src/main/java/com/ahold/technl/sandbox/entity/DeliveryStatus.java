package com.ahold.technl.sandbox.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

/** Delivery status aligned to API contract (IN_PROGRESS or DELIVERED). */
@Schema(description = "Delivery status")
public enum DeliveryStatus {
  IN_PROGRESS,
  DELIVERED;

  @JsonCreator
  public static DeliveryStatus from(String value) {
    if (value == null) {
      return null;
    }
    return DeliveryStatus.valueOf(value.toUpperCase());
  }

  @JsonValue
  public String toValue() {
    return name();
  }
}
