package com.ahold.technl.sandbox.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ahold.technl.sandbox.dto.BusinessSummaryResponse;
import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.dto.DeliveryResponse;
import com.ahold.technl.sandbox.entity.Delivery;
import com.ahold.technl.sandbox.entity.DeliveryStatus;
import com.ahold.technl.sandbox.exception.DeliveryNotFoundException;
import com.ahold.technl.sandbox.mapper.DeliveryMapper;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for DeliveryService.
 *
 * <p>These tests cover delivery creation, retrieval, business summary calculations, and error
 * handling scenarios to ensure robust service functionality.
 *
 * @author Backend Service Team
 */
@DisplayName("DeliveryService Unit Tests")
class DeliveryServiceTest {

  private DeliveryRepository deliveryRepository;
  private DeliveryMapper deliveryMapper;
  private DeliveryService deliveryService;

  @BeforeEach
  void setUp() {
    deliveryRepository = mock(DeliveryRepository.class);
    deliveryMapper = mock(DeliveryMapper.class);
    deliveryService = new DeliveryService(deliveryRepository, deliveryMapper);
  }

  @Test
  @DisplayName("Should create a delivery successfully")
  void testCreateDeliverySuccess() {
    CreateDeliveryRequest request =
        new CreateDeliveryRequest(
            "AHV-589", "Stationsstraat 12, 1234 AB Amsterdam", Instant.now(), null, new DeliveryStatus.InProgress());

    Delivery entity = Delivery.builder().vehicleId(request.vehicleId()).build();
    Delivery savedDelivery =
        Delivery.builder()
            .id(UUID.randomUUID())
            .vehicleId(request.vehicleId())
            .address(request.address())
            .build();

    DeliveryResponse expectedResponse =
        new DeliveryResponse(
            savedDelivery.getId(),
            savedDelivery.getVehicleId(),
            savedDelivery.getAddress(),
            request.startedAt(),
            null,
            new DeliveryStatus.InProgress());

    when(deliveryMapper.toEntity(request)).thenReturn(entity);
    when(deliveryRepository.save(any(Delivery.class))).thenReturn(savedDelivery);
    when(deliveryMapper.toResponse(savedDelivery)).thenReturn(expectedResponse);

    DeliveryResponse result = deliveryService.createDelivery(request);

    assertNotNull(result);
    assertEquals(result.id(), savedDelivery.getId());
    verify(deliveryRepository, times(1)).save(any(Delivery.class));
  }

  @Test
  @DisplayName("Should find delivery by ID successfully")
  void testFindByIdSuccess() {
    UUID deliveryId = UUID.randomUUID();
    Delivery delivery =
        Delivery.builder()
            .id(deliveryId)
            .vehicleId("AHV-589")
            .address("Stationsstraat 12")
            .build();

    when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.of(delivery));

    Delivery result = deliveryService.findById(deliveryId);

    assertNotNull(result);
    assertEquals(delivery.getId(), result.getId());
    verify(deliveryRepository, times(1)).findById(deliveryId);
  }

  @Test
  @DisplayName("Should throw exception when delivery not found")
  void testFindByIdNotFound() {
    UUID deliveryId = UUID.randomUUID();

    when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.empty());

    assertThrows(DeliveryNotFoundException.class, () -> deliveryService.findById(deliveryId));
    verify(deliveryRepository, times(1)).findById(deliveryId);
  }

  @Test
  @DisplayName("Should calculate business summary for yesterday")
  void testGetYesterdayBusinessSummary() {
    ZoneId amsterdamZone = ZoneId.of("Europe/Amsterdam");
    LocalDate yesterday = LocalDate.now(amsterdamZone).minusDays(1);
    ZonedDateTime startOfDay = yesterday.atStartOfDay(amsterdamZone);
    ZonedDateTime endOfDay = yesterday.plusDays(1).atStartOfDay(amsterdamZone);

    Instant start1 = startOfDay.plusHours(1).toInstant();
    Instant start2 = startOfDay.plusHours(2).toInstant();

    List<Delivery> deliveries =
        List.of(
            Delivery.builder().id(UUID.randomUUID()).startedAt(start1).build(),
            Delivery.builder().id(UUID.randomUUID()).startedAt(start2).build());

    when(deliveryRepository.findByStartedAtBetweenOrderByStartedAtAsc(
            startOfDay.toInstant(), endOfDay.toInstant()))
        .thenReturn(deliveries);

    BusinessSummaryResponse result = deliveryService.getYesterdayBusinessSummary();

    assertNotNull(result);
    assertEquals(2, result.deliveries());
    assertEquals(60L, result.averageMinutesBetweenDeliveryStart());
  }

  @Test
  @DisplayName("Should handle empty delivery list for business summary")
  void testGetYesterdayBusinessSummaryEmpty() {
    ZoneId amsterdamZone = ZoneId.of("Europe/Amsterdam");
    LocalDate yesterday = LocalDate.now(amsterdamZone).minusDays(1);
    ZonedDateTime startOfDay = yesterday.atStartOfDay(amsterdamZone);
    ZonedDateTime endOfDay = yesterday.plusDays(1).atStartOfDay(amsterdamZone);

    when(deliveryRepository.findByStartedAtBetweenOrderByStartedAtAsc(
            startOfDay.toInstant(), endOfDay.toInstant()))
        .thenReturn(List.of());

    BusinessSummaryResponse result = deliveryService.getYesterdayBusinessSummary();

    assertNotNull(result);
    assertEquals(0, result.deliveries());
  }
}
