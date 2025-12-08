package com.ahold.technl.sandbox.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "invoice.service")
public class InvoiceServiceProperties {

  @NotBlank
  private String baseUrl = "http://localhost:8000";
}
