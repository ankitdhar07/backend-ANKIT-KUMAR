package com.ahold.technl.sandbox.entity.converter;

import com.ahold.technl.sandbox.entity.DeliveryStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for DeliveryStatus sealed interface. Converts between sealed interface types and
 * database string representation.
 */
@Converter(autoApply = true)
public class DeliveryStatusConverter implements AttributeConverter<DeliveryStatus, String> {

  @Override
  public String convertToDatabaseColumn(DeliveryStatus status) {
    if (status == null) {
      return null;
    }

    // Pattern matching to convert to string
    return switch (status) {
      case DeliveryStatus.InProgress ignored -> "IN_PROGRESS";
      case DeliveryStatus.Delivered ignored -> "DELIVERED";
    };
  }

  @Override
  public DeliveryStatus convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }

    return DeliveryStatus.fromString(dbData);
  }
}
