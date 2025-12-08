package com.ahold.technl.sandbox.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI deliveryServiceOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Albert Heijn Delivery Service API")
                .description("Microservice for managing delivery operations and invoicing")
                .version("1.0.0")
                .contact(new Contact().name("Albert Heijn Engineering").email("engineering@ah.nl")))
        .servers(
            List.of(new Server().url("http://localhost:8080").description("Development Server")));
  }
}
