package com.ahold.technl.sandbox.entity;

import com.ahold.technl.sandbox.entity.converter.DeliveryStatusConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "deliveries",
    indexes = {
      @Index(name = "idx_vehicle_id", columnList = "vehicle_id"),
      @Index(name = "idx_status", columnList = "status"),
      @Index(name = "idx_started_at", columnList = "started_at")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Delivery {

  @Id
  @Column(name = "id", nullable = false, updatable = false)
  private UUID id;

  @Column(name = "vehicle_id", nullable = false, length = 50)
  private String vehicleId;

  @Column(name = "address", nullable = false, length = 500)
  private String address;

  @Column(name = "started_at", nullable = false)
  private Instant startedAt;

  @Column(name = "finished_at")
  private Instant finishedAt;

  @Convert(converter = DeliveryStatusConverter.class)
  @Column(name = "status", nullable = false, length = 20)
  private DeliveryStatus status;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Version
  @Column(name = "version")
  private Long version;
}
