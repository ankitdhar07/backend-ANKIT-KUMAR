package com.ahold.technl.sandbox.service;

import com.ahold.technl.sandbox.dto.BusinessSummaryResponse;
import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.dto.DeliveryResponse;
import com.ahold.technl.sandbox.entity.Delivery;
import com.ahold.technl.sandbox.exception.DeliveryNotFoundException;
import com.ahold.technl.sandbox.mapper.DeliveryMapper;
import com.ahold.technl.sandbox.repository.DeliveryRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for creating deliveries and summarizing their performance. */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

  private static final ZoneId AMSTERDAM_ZONE = ZoneId.of("Europe/Amsterdam");

  private final DeliveryRepository deliveryRepository;
  private final DeliveryMapper deliveryMapper;

  /**
   * Creates a new delivery after validation. Validation is handled by annotation-based validators.
   *
   * @param request the delivery creation request
   * @return the created delivery response
   */
  @Transactional
  public DeliveryResponse createDelivery(CreateDeliveryRequest request) {
    log.debug("Creating delivery for vehicle: {}", request.vehicleId());

    Delivery delivery = deliveryMapper.toEntity(request);
    delivery.setId(UUID.randomUUID());

    Delivery savedDelivery = deliveryRepository.save(delivery);

    log.debug("Created delivery with ID: {}", savedDelivery.getId());
    return deliveryMapper.toResponse(savedDelivery);
  }

  /**
   * Retrieves business summary for yesterday in Amsterdam timezone. Calculates total deliveries
   * started and average time between starts.
   *
   * @return business summary for yesterday
   */
  @Transactional(readOnly = true)
  public BusinessSummaryResponse getYesterdayBusinessSummary() {
    LocalDate yesterday = LocalDate.now(AMSTERDAM_ZONE).minusDays(1);
    ZonedDateTime startOfDay = yesterday.atStartOfDay(AMSTERDAM_ZONE);
    ZonedDateTime endOfDay = yesterday.plusDays(1).atStartOfDay(AMSTERDAM_ZONE);

    log.debug("Calculating business summary for {} (Amsterdam time)", yesterday);

    List<Delivery> deliveries =
        deliveryRepository.findByStartedAtBetweenOrderByStartedAtAsc(
            startOfDay.toInstant(), endOfDay.toInstant());

    int deliveryCount = deliveries.size();
    Long averageMinutes = calculateAverageMinutesBetweenStarts(deliveries);

    log.debug(
        "Found {} deliveries with average {} minutes between starts",
        deliveryCount,
        averageMinutes);

    return new BusinessSummaryResponse(deliveryCount, averageMinutes);
  }

  /**
   * Finds a delivery by ID or throws exception if not found.
   *
   * @param deliveryId the delivery identifier
   * @return the found delivery
   * @throws DeliveryNotFoundException if delivery not found
   */
  @Transactional(readOnly = true)
  public Delivery findById(UUID deliveryId) {
    log.debug("Finding delivery by ID: {}", deliveryId);

    return deliveryRepository
        .findById(deliveryId)
        .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));
  }

  /**
   * Calculates average minutes between consecutive delivery starts. Returns null if less than 2
   * deliveries.
   *
   * @param deliveries sorted list of deliveries
   * @return average minutes or null
   */
  private Long calculateAverageMinutesBetweenStarts(List<Delivery> deliveries) {
    if (deliveries.size() < 2) {
      return null;
    }

    long totalMinutes = 0;
    int intervals = 0;

    for (int i = 1; i < deliveries.size(); i++) {
      Instant previous = deliveries.get(i - 1).getStartedAt();
      Instant current = deliveries.get(i).getStartedAt();

      long minutesBetween = ChronoUnit.MINUTES.between(previous, current);
      totalMinutes += minutesBetween;
      intervals++;
    }

    return intervals > 0 ? totalMinutes / intervals : null;
  }
}
