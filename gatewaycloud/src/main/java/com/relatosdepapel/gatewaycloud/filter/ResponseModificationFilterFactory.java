package com.relatosdepapel.gatewaycloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;

/**
 * Filtro que modifica las respuestas del servidor
 * Agregar headers CORS, versión de API, etc.
 */
@Component
public class ResponseModificationFilterFactory extends AbstractGatewayFilterFactory<ResponseModificationFilterFactory.Config> {

    public ResponseModificationFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            return chain.filter(exchange).doOnSuccess(x -> {
                ServerHttpResponse response = exchange.getResponse();

                // Agregar headers personalizados
                response.getHeaders().add("X-Gateway-Version", "1.0");
                response.getHeaders().add("X-Service-Name", "relatos-de-papel-gateway");

                // CORS headers
                response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
                response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, 
                    "GET, POST, PUT, DELETE, PATCH, OPTIONS");
                response.getHeaders().add(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, 
                    "Content-Type, Authorization");

                // Header de timestamp
                response.getHeaders().add("X-Response-Timestamp", String.valueOf(System.currentTimeMillis()));
            });
        };
    }

    public static class Config {
        // Configuración futura si es necesaria
    }
}
