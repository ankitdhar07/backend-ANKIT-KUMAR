package com.ahold.technl.sandbox.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Error response with details")
public record ErrorResponse(
    Instant timestamp,
    Integer status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors) {}
