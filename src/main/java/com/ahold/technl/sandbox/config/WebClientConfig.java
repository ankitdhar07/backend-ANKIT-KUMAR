package com.ahold.technl.sandbox.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

  private final InvoiceServiceProperties properties;

  @Bean
  public WebClient invoiceWebClient(WebClient.Builder builder) {
    return builder
        .baseUrl(properties.getBaseUrl())
        .build();
  }

  @Bean
  public WebClient.Builder webClientBuilder() {
    return WebClient.builder();
  }
}
