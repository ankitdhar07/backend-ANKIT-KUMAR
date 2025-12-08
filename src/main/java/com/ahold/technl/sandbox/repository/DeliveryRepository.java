package com.ahold.technl.sandbox.repository;

import com.ahold.technl.sandbox.entity.Delivery;
import com.ahold.technl.sandbox.entity.DeliveryStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {

  /*
   * Finds all deliveries that started within a specific time range, ordered by
   * start time.
   */

  List<Delivery> findByStartedAtBetweenOrderByStartedAtAsc(Instant startTime, Instant endTime);

  /*
   * Finds all deliveries for a specific vehicle.
   */

  List<Delivery> findByVehicleId(String vehicleId);

  /*
   * Finds all deliveries with a specific status.
   */

  List<Delivery> findByStatus(DeliveryStatus status);

  /*
   * Counts deliveries started within a time range.
   */

  @Query(
      "SELECT COUNT(d) FROM Delivery d WHERE d.startedAt >= :startTime AND d.startedAt < :endTime")
  long countDeliveriesStartedBetween(
      @Param("startTime") Instant startTime, @Param("endTime") Instant endTime);
}
