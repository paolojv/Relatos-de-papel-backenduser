package com.relatosdepapel.users_service.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.relatosdepapel.users_service.dto.AuthResponse;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
@SuppressWarnings("null")
public class PhantomTokenService {

	private static final long TOKEN_TTL_SECONDS = 900;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final char[] ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray();

	private final StringRedisTemplate redisTemplate;
	private final SecretKey jwtSecretKey;

	public PhantomTokenService(
		StringRedisTemplate redisTemplate,
		@Value("${security.jwt.secret}") String jwtSecret
	) {
		this.redisTemplate = redisTemplate;
		this.jwtSecretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	public AuthResponse generateToken(String username, List<String> roles) {
		String opaqueToken = generateOpaqueToken();
		List<String> safeRoles = roles == null || roles.isEmpty() ? List.of("ROLE_USER") : roles;
		String jwt = buildJwt(username, safeRoles);

		redisTemplate.opsForValue().set(opaqueToken, jwt, TOKEN_TTL_SECONDS, TimeUnit.SECONDS);

		return new AuthResponse(
			opaqueToken,
			jwt,
			"Bearer",
			TOKEN_TTL_SECONDS,
			"Opaque token and JWT generated"
		);
	}

	public Optional<AuthResponse> validateOpaqueToken(String opaqueToken) {
		String jwt = redisTemplate.opsForValue().get(opaqueToken);
		if (jwt == null || !isJwtValid(jwt)) {
			return Optional.empty();
		}

		Long ttl = redisTemplate.getExpire(opaqueToken, TimeUnit.SECONDS);
		long remainingTtl = ttl != null && ttl > 0 ? ttl : TOKEN_TTL_SECONDS;

		return Optional.of(new AuthResponse(
			opaqueToken,
			jwt,
			"Bearer",
			remainingTtl,
			"Opaque token is valid"
		));
	}

	public Optional<AuthResponse> refreshToken(String opaqueToken) {
		String jwt = redisTemplate.opsForValue().get(opaqueToken);
		if (jwt == null || !isJwtValid(jwt)) {
			return Optional.empty();
		}

		Claims claims = parseClaims(jwt);
		String username = claims.getSubject();

		@SuppressWarnings("unchecked")
		List<String> roles = (List<String>) claims.getOrDefault("roles", List.of("ROLE_USER"));

		redisTemplate.delete(opaqueToken);
		return Optional.of(generateToken(username, roles));
	}

	public Optional<String> resolveJwtFromOpaqueToken(String opaqueToken) {
		String jwt = redisTemplate.opsForValue().get(opaqueToken);
		if (jwt == null || !isJwtValid(jwt)) {
			return Optional.empty();
		}
		return Optional.of(jwt);
	}

	public Claims parseClaims(String jwt) {
		return Jwts.parser()
			.verifyWith(jwtSecretKey)
			.build()
			.parseSignedClaims(jwt)
			.getPayload();
	}

	public boolean isJwtValid(String jwt) {
		try {
			parseClaims(jwt);
			return true;
		} catch (Exception ex) {
			return false;
		}
	}

	private String buildJwt(String username, List<String> roles) {
		Instant now = Instant.now();
		Instant expiresAt = now.plusSeconds(TOKEN_TTL_SECONDS);

		return Jwts.builder()
			.subject(username)
			.claims(Map.of("roles", roles))
			.issuedAt(Date.from(now))
			.expiration(Date.from(expiresAt))
			.signWith(jwtSecretKey, Jwts.SIG.HS256)
			.compact();
	}

	private String generateOpaqueToken() {
		int length = 64;
		char[] buffer = new char[length];
		for (int i = 0; i < length; i++) {
			buffer[i] = ALPHABET[SECURE_RANDOM.nextInt(ALPHABET.length)];
		}
		return new String(buffer);
	}
}