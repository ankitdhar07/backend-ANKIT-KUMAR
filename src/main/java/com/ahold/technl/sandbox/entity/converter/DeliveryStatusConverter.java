package com.ahold.technl.sandbox.entity.converter;

import com.ahold.technl.sandbox.entity.DeliveryStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** JPA converter for DeliveryStatus enum to persist string values. */
@Converter(autoApply = true)
public class DeliveryStatusConverter implements AttributeConverter<DeliveryStatus, String> {

  @Override
  public String convertToDatabaseColumn(DeliveryStatus status) {
    if (status == null) {
      return null;
    }

    return status.name();
  }

  @Override
  public DeliveryStatus convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }

    return DeliveryStatus.from(dbData);
  }
}
