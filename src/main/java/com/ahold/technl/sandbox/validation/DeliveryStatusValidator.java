package com.ahold.technl.sandbox.validation;

import com.ahold.technl.sandbox.dto.CreateDeliveryRequest;
import com.ahold.technl.sandbox.entity.DeliveryStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Validator using Java 21 pattern matching with switch expressions. */
public class DeliveryStatusValidator
    implements ConstraintValidator<ValidDeliveryStatus, CreateDeliveryRequest> {

  @Override
  public boolean isValid(CreateDeliveryRequest request, ConstraintValidatorContext context) {
    if (request == null || request.status() == null) {
      return true;
    }

    context.disableDefaultConstraintViolation();

    // Java 21 pattern matching with switch
    return switch (request.status()) {
      case DeliveryStatus.InProgress ignored -> validateInProgress(request, context);
      case DeliveryStatus.Delivered ignored -> validateDelivered(request, context);
    };
  }

  private boolean validateInProgress(
      CreateDeliveryRequest request, ConstraintValidatorContext context) {
    if (request.finishedAt() != null) {
      context
          .buildConstraintViolationWithTemplate(
              "Field 'finishedAt' must be null for status IN_PROGRESS")
          .addPropertyNode("finishedAt")
          .addConstraintViolation();
      return false;
    }
    return true;
  }

  private boolean validateDelivered(
      CreateDeliveryRequest request, ConstraintValidatorContext context) {
    boolean isValid = true;

    if (request.finishedAt() == null) {
      context
          .buildConstraintViolationWithTemplate(
              "Field 'finishedAt' must be provided for status DELIVERED")
          .addPropertyNode("finishedAt")
          .addConstraintViolation();
      isValid = false;
    }

    if (request.finishedAt() != null
        && request.startedAt() != null
        && request.finishedAt().isBefore(request.startedAt())) {
      context
          .buildConstraintViolationWithTemplate("Field 'finishedAt' cannot be before 'startedAt'")
          .addPropertyNode("finishedAt")
          .addConstraintViolation();
      isValid = false;
    }

    return isValid;
  }
}
