package com.ahold.technl.sandbox.controller;

import com.ahold.technl.sandbox.dto.BusinessSummaryResponse;
import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.dto.DeliveryResponse;
import com.ahold.technl.sandbox.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
@Tag(name = "Delivery Management", description = "APIs for managing delivery operations")
public class DeliveryController {

  private final DeliveryService deliveryService;

  @Operation(
      summary = "Create a new delivery",
      description =
          "Creates a new delivery with the provided details. "
              + "Status IN_PROGRESS requires finishedAt to be null. "
              + "Status DELIVERED requires finishedAt to be provided.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Delivery created successfully",
            content = @Content(schema = @Schema(implementation = DeliveryResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PostMapping
  public ResponseEntity<DeliveryResponse> createDelivery(
      @Valid @RequestBody CreateDeliveryRequest request) {
    log.info("Creating delivery for vehicle: {}", request.vehicleId());
    DeliveryResponse response = deliveryService.createDelivery(request);
    log.info("Successfully created delivery with ID: {}", response.id());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Operation(
      summary = "Get business summary for yesterday",
      description =
          "Returns summary statistics for deliveries started yesterday in Amsterdam timezone")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Summary retrieved successfully",
            content = @Content(schema = @Schema(implementation = BusinessSummaryResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @GetMapping("/business-summary")
  public ResponseEntity<BusinessSummaryResponse> getBusinessSummary() {
    log.info("Retrieving yesterday's business summary");
    BusinessSummaryResponse summary = deliveryService.getYesterdayBusinessSummary();
    log.info(
        "Business summary: {} deliveries, {} min avg",
        summary.deliveries(),
        summary.averageMinutesBetweenDeliveryStart());
    return ResponseEntity.ok(summary);
  }
}
