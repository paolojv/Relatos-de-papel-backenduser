package com.relatosdepapel.gatewaycloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * Filtro personalizado para agregar headers de transformación a peticiones
 * 
 * Ejemplo: AddTransformationHeader=transformationType=POST-to-GET
 */
@Component
public class RequestTransformationFilterFactory extends AbstractGatewayFilterFactory<RequestTransformationFilterFactory.Config> {

    public RequestTransformationFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Agregar header de transformación
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-Transformation", config.getTransformationType())
                    .header("X-Transformed-At", String.valueOf(System.currentTimeMillis()))
                    .build();

            exchange = exchange.mutate().request(modifiedRequest).build();
            return chain.filter(exchange);
        };
    }

    public static class Config {
        private String transformationType = "none";

        public String getTransformationType() {
            return transformationType;
        }

        public void setTransformationType(String transformationType) {
            this.transformationType = transformationType;
        }
    }
}
