package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.client.dto.CreateInvoiceResponse;
import com.ahold.technl.sandbox.dto.InvoiceResponse;
import java.util.UUID;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for converting invoice-related objects between different layers.
 *
 * <p>This mapper provides type-safe transformations between invoice DTOs and responses using
 * MapStruct's compile-time code generation. It ensures consistency and eliminates manual mapping
 * boilerplate.
 *
 * @author Backend Service Team
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InvoiceMapper {

  /**
   * Maps a delivery ID and invoice creation response to an invoice response DTO.
   *
   * @param deliveryId the delivery identifier
   * @param response the invoice creation response from third-party service
   * @return invoice response DTO
   */
  default InvoiceResponse toResponse(UUID deliveryId, CreateInvoiceResponse response) {
    return new InvoiceResponse(deliveryId, response.id());
  }
}
