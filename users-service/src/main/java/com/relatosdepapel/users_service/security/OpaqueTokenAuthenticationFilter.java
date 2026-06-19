package com.relatosdepapel.users_service.security;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.relatosdepapel.users_service.service.PhantomTokenService;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OpaqueTokenAuthenticationFilter extends OncePerRequestFilter {

	private final PhantomTokenService phantomTokenService;

	public OpaqueTokenAuthenticationFilter(PhantomTokenService phantomTokenService) {
		this.phantomTokenService = phantomTokenService;
	}

	@Override
	protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
		String path = request.getRequestURI();
		return path.startsWith("/auth/");
	}

	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain)
		throws ServletException, IOException {

		String authorization = request.getHeader("Authorization");
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String opaqueToken = authorization.substring(7);
		phantomTokenService.resolveJwtFromOpaqueToken(opaqueToken).ifPresent(jwt -> {
			Claims claims = phantomTokenService.parseClaims(jwt);
			String username = claims.getSubject();

			@SuppressWarnings("unchecked")
			List<String> roles = (List<String>) claims.getOrDefault("roles", Collections.emptyList());

			List<SimpleGrantedAuthority> authorities = roles.stream()
				.map(SimpleGrantedAuthority::new)
				.toList();

			UsernamePasswordAuthenticationToken authentication =
				new UsernamePasswordAuthenticationToken(username, null, authorities);

			SecurityContextHolder.getContext().setAuthentication(authentication);
		});

		filterChain.doFilter(request, response);
	}
}