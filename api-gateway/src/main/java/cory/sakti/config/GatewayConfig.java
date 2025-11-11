package cory.sakti.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // User Service
                .route("user-service", r -> r
                        .path("/api/v1/users/**")
                        .uri("lb://user-service"))

                // Payment Service
                .route("payment-service", r -> r
                        .path("/api/v1/payments/**")
                        .uri("lb://payment-service"))

                // Order Service
                .route("order-service", r -> r
                        .path("/api/v1/orders/**")
                        .uri("lb://order-service"))

                // Account Service
                .route("account-service", r -> r
                        .path("/api/v1/accounts/**")
                        .uri("lb://account-service"))

                // Transaction Service
                .route("transaction-service", r -> r
                        .path("/api/v1/transactions/**")
                        .uri("lb://transaction-service"))

                .build();
    }
}