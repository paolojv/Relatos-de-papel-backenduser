package com.relatosdepapel.gatewaycloud.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * Filtro que valida un token/API-Key en headers
 * Si no existe o no es válido, rechaza la solicitud
 */
@Component
@SuppressWarnings("null")
public class AuthenticationFilterFactory extends AbstractGatewayFilterFactory<AuthenticationFilterFactory.Config> {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilterFactory.class);

    public AuthenticationFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Obtener header de autenticación
            String authHeader = request.getHeaders().getFirst(config.getHeaderName());

            // Validar que existe el header
            if (authHeader == null || authHeader.isEmpty()) {
                logger.warn("❌ AUTENTICACIÓN FALLIDA | Header '{}' no encontrado", config.getHeaderName());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            // Validar que coincida con token esperado
            if (!isValidToken(authHeader, config.getValidToken())) {
                logger.warn("❌ AUTENTICACIÓN FALLIDA | Token inválido");
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            logger.info("✓ AUTENTICACIÓN EXITOSA | Token válido");

            // Agregar información al request para servicios internos
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Authenticated", "true")
                    .header("X-Auth-Timestamp", String.valueOf(System.currentTimeMillis()))
                    .build();

            exchange = exchange.mutate().request(modifiedRequest).build();
            return chain.filter(exchange);
        };
    }

    private boolean isValidToken(String token, String expectedToken) {
        // En producción, usar JWT, OAuth2, etc.
        return token.equals("Bearer " + expectedToken) || token.equals(expectedToken);
    }

    public static class Config {
        private String headerName = "Authorization";
        private String validToken = "secret-api-key";

        public String getHeaderName() {
            return headerName;
        }

        public void setHeaderName(String headerName) {
            this.headerName = headerName;
        }

        public String getValidToken() {
            return validToken;
        }

        public void setValidToken(String validToken) {
            this.validToken = validToken;
        }
    }
}
