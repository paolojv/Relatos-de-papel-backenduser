package com.relatosdepapel.gatewaycloud.filter;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@SuppressWarnings("null")
public class PhantomTokenValidationFilter extends AbstractGatewayFilterFactory<PhantomTokenValidationFilter.Config> {

    private static final Logger logger = LoggerFactory.getLogger(PhantomTokenValidationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final WebClient.Builder webClientBuilder;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public PhantomTokenValidationFilter(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String requestPath = request.getURI().getPath();

            String validationUri = normalizeText(config.getValidationUri(), "http://users-service/auth/validate");
            String accessTokenHeader = normalizeText(config.getAccessTokenHeader(), "accessToken");
            List<String> publicPaths = sanitizePublicPaths(config.getPublicPaths());

            if (isPublicPath(requestPath, publicPaths)) {
                return chain.filter(exchange);
            }

            String authorizationHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            String opaqueToken = extractBearerToken(authorizationHeader);
            if (opaqueToken == null) {
                return unauthorized(exchange, "Header Authorization ausente o inválido para path {}", requestPath);
            }

            return webClientBuilder
                    .build()
                    .post()
                    .uri(validationUri)
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                    .bodyValue(new TokenValidationRequest(opaqueToken))
                    .retrieve()
                    .bodyToMono(TokenValidationResponse.class)
                    .flatMap(validationResponse -> {
                        if (validationResponse == null || !Boolean.TRUE.equals(validationResponse.valid())) {
                            return unauthorized(exchange, "users-service reportó token inválido para path {}", requestPath);
                        }

                        String jwt = resolveJwt(validationResponse);
                        if (jwt == null || jwt.isBlank()) {
                            return unauthorized(exchange, "users-service validó pero no devolvió JWT para path {}", requestPath);
                        }

                        ServerHttpRequest mutatedRequest = request.mutate()
                                .headers(headers -> {
                                    headers.remove(HttpHeaders.AUTHORIZATION);
                                    headers.set(accessTokenHeader, jwt);
                                })
                                .build();

                        return chain.filter(exchange.mutate().request(mutatedRequest).build());
                    })
                    .onErrorResume(WebClientResponseException.class,
                            ex -> unauthorized(exchange,
                                    "Error llamando a users-service (status=" + ex.getStatusCode() + ") para path {}",
                                    requestPath))
                    .onErrorResume(ex -> unauthorized(exchange,
                            "Error inesperado validando token opaco para path {}",
                            requestPath));
        };
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("validationUri", "publicPaths", "accessTokenHeader");
    }

    private boolean isPublicPath(String requestPath, List<String> publicPaths) {
        return publicPaths.stream().anyMatch(pattern -> pathMatcher.match(pattern, requestPath));
    }

    private List<String> sanitizePublicPaths(List<String> configuredPublicPaths) {
        if (configuredPublicPaths == null) {
            return List.of("/auth/**");
        }

        List<String> sanitized = configuredPublicPaths.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(pattern -> !pattern.isEmpty())
                .toList();

        return sanitized.isEmpty() ? List.of("/auth/**") : sanitized;
    }

    private String normalizeText(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        return token.isBlank() ? null : token;
    }

    private String resolveJwt(TokenValidationResponse response) {
        if (response.jwt() != null && !response.jwt().isBlank()) {
            return response.jwt();
        }
        if (response.accessToken() != null && !response.accessToken().isBlank()) {
            return response.accessToken();
        }
        if (response.token() != null && !response.token().isBlank()) {
            return response.token();
        }
        return null;
    }

    private reactor.core.publisher.Mono<Void> unauthorized(
            org.springframework.web.server.ServerWebExchange exchange,
            String message,
            String requestPath) {
        logger.warn(message, requestPath);
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    public static class Config {
        private String validationUri = "http://users-service/auth/validate";
        private List<String> publicPaths = List.of("/auth/**");
        private String accessTokenHeader = "accessToken";

        public String getValidationUri() {
            return validationUri;
        }

        public void setValidationUri(String validationUri) {
            this.validationUri = validationUri;
        }

        public List<String> getPublicPaths() {
            return publicPaths;
        }

        public void setPublicPaths(List<String> publicPaths) {
            this.publicPaths = publicPaths;
        }

        public String getAccessTokenHeader() {
            return accessTokenHeader;
        }

        public void setAccessTokenHeader(String accessTokenHeader) {
            this.accessTokenHeader = accessTokenHeader;
        }
    }

    public record TokenValidationRequest(String token) {
    }

    public record TokenValidationResponse(Boolean valid, String jwt, String accessToken, String token) {
    }
}
