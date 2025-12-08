package com.ahold.technl.sandbox.controller;

import com.ahold.technl.sandbox.dto.InvoiceRequest;
import com.ahold.technl.sandbox.dto.InvoiceResponse;
import com.ahold.technl.sandbox.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Handles invoice submission endpoints for deliveries. */
@Slf4j
@Validated
@RestController
@RequestMapping("/deliveries/invoice")
@RequiredArgsConstructor
@Tag(name = "Invoice Management", description = "APIs for managing delivery invoices")
public class InvoiceController {

  private final InvoiceService invoiceService;

  @Operation(
      summary = "Send invoices for deliveries",
      description =
          "Sends invoices to customers for the specified deliveries using third-party service. "
              + "Processes multiple deliveries in parallel for optimal performance.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Invoices sent successfully",
            content = @Content(schema = @Schema(implementation = InvoiceResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid delivery IDs"),
        @ApiResponse(responseCode = "404", description = "One or more deliveries not found"),
        @ApiResponse(responseCode = "502", description = "Third-party invoice service unavailable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PostMapping
  public ResponseEntity<List<InvoiceResponse>> sendInvoices(
      @Valid @RequestBody InvoiceRequest request) {
    log.info("Processing invoice request for {} deliveries", request.deliveryIds().size());

    List<InvoiceResponse> responses = invoiceService.sendInvoices(request.deliveryIds());

    log.info("Successfully processed {} invoices", responses.size());
    return ResponseEntity.ok(responses);
  }
}
