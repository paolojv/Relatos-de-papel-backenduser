package com.relatosdepapel.gatewaycloud.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;

/**
 * Filtro global que intercepta TODAS las peticiones
 * Registra información de la solicitud y respuesta
 */
@Configuration
public class LoggingFilter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    @Bean
    public GlobalFilter loggingGlobalFilter() {
        return (exchange, chain) -> {
            ServerWebExchange newExchange = exchange;
            long startTime = System.currentTimeMillis();

            // Log de entrada
            logger.info(">>> ENTRADA | Método: {} | Ruta: {} | Remota: {}",
                    exchange.getRequest().getMethod(),
                    exchange.getRequest().getPath(),
                    exchange.getRequest().getRemoteAddress());

            // Log de headers importantes
            exchange.getRequest().getHeaders().forEach((name, values) -> {
                if (name.startsWith("X-") || name.equals("Authorization")) {
                    logger.debug("    Header: {} = {}", name, values);
                }
            });

            // Continuar con la cadena de filtros
            return chain.filter(newExchange).doFinally(signalType -> {
                long duration = System.currentTimeMillis() - startTime;

                // Log de salida
                logger.info("<<< SALIDA | Código: {} | Duración: {}ms",
                        exchange.getResponse().getStatusCode(),
                        duration);
            });
        };
    }
}
