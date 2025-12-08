package com.ahold.technl.sandbox.entity;

import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Sealed interface representing delivery status. Uses sealed types for exhaustive pattern matching
 * and type safety.
 */
@Schema(description = "Delivery status")
public sealed interface DeliveryStatus permits DeliveryStatus.InProgress, DeliveryStatus.Delivered {

  @Schema(description = "Delivery is currently in progress")
  record InProgress() implements DeliveryStatus {
    @Override
    @JsonValue
    public String toString() {
      return "IN_PROGRESS";
    }
  }

  @Schema(description = "Delivery has been completed")
  record Delivered() implements DeliveryStatus {
    @Override
    @JsonValue
    public String toString() {
      return "DELIVERED";
    }
  }

  /** Factory method for creating status from string. */
  static DeliveryStatus fromString(String status) {
    return switch (status) {
      case "IN_PROGRESS" -> new InProgress();
      case "DELIVERED" -> new Delivered();
      default -> throw new IllegalArgumentException("Unknown status: " + status);
    };
  }

  /** Check if delivery is in progress. */
  default boolean isInProgress() {
    return this instanceof InProgress;
  }

  /** Check if delivery is delivered. */
  default boolean isDelivered() {
    return this instanceof Delivered;
  }
}
