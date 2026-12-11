package com.roombooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures the OpenAPI/Swagger documentation for the REST API. */
@Configuration
public class OpenApiConfig {

    /** Creates the OpenAPI document with the project title and description. */
    @Bean
    public OpenAPI roomBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Room Booking System API")
                        .version("1.0")
                        .description("REST API for managing rooms and bookings."));
    }
}
