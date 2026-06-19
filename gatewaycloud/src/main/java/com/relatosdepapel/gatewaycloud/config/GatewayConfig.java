package com.relatosdepapel.gatewaycloud.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(r -> r.path("/v1/catalogue/**")
                        .filters(f -> f.stripPrefix(2).prefixPath("/api/books")
                                .addRequestHeader("X-API-Version", "v1"))
                        .uri("lb://catalogue-service"))
                .route(r -> r.path("/api/v2/books/search").and().method("POST")
                        .filters(f -> f.setPath("/api/books/search/combined")
                                .addRequestHeader("X-Route-Translated", "POST-to-GET"))
                        .uri("lb://catalogue-service"))
                .route(r -> r.path("/internal/orders/**").and().method("POST")
                        .filters(f -> f.stripPrefix(1)
                                .addRequestHeader("X-Internal-Service", "true")
                                .addRequestHeader("X-Request-ID", java.util.UUID.randomUUID().toString()))
                        .uri("lb://order-service"))
                .route(r -> r.path("/my/orders/**").and().method("GET")
                        .filters(f -> f.setPath("/api/orders/user/${id}")
                                .addRequestHeader("X-Client-Portal", "true"))
                        .uri("lb://order-service"))
                .route(r -> r.path("/admin/reports/books").and().method("GET")
                        .filters(f -> f.setPath("/api/books")
                                .addRequestHeader("X-Admin-Report", "true"))
                        .uri("lb://catalogue-service"))
                .route(r -> r.path("/books", "/books/**")
                        .filters(f -> f.prefixPath("/api")
                                .addRequestHeader("X-Public-Access", "true"))
                        .uri("lb://catalogue-service"))
                .build();
    }
}
