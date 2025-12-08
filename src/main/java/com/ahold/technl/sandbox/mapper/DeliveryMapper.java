package com.ahold.technl.sandbox.mapper;

import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.dto.DeliveryResponse;
import com.ahold.technl.sandbox.entity.Delivery;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DeliveryMapper {

  /**
   * Maps CreateDeliveryRequest record to Delivery entity. ID is set separately in the service
   * layer.
   *
   * @param request the creation request record
   * @return delivery entity without ID
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "version", ignore = true)
  Delivery toEntity(CreateDeliveryRequest request);

  /**
   * Maps Delivery entity to DeliveryResponse record.
   *
   * @param delivery the delivery entity
   * @return delivery response record
   */
  DeliveryResponse toResponse(Delivery delivery);
}
