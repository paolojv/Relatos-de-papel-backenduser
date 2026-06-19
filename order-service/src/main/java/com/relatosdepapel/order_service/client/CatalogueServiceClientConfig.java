package com.relatosdepapel.order_service.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuración del cliente HTTP con @LoadBalanced para resolver
 * nombres de servicios desde Eureka
 */
@Configuration
public class CatalogueServiceClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient catalogueServiceRestClient(RestClient.Builder builder) {
        return builder.build();
    }
}
