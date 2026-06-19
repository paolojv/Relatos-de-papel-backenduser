package com.relatosdepapel.users_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.relatosdepapel.users_service.dto.AuthRequest;
import com.relatosdepapel.users_service.dto.AuthResponse;
import com.relatosdepapel.users_service.dto.RegistrationRequest;
import com.relatosdepapel.users_service.dto.RegisteredUser;
import com.relatosdepapel.users_service.service.PhantomTokenService;
import com.relatosdepapel.users_service.service.UserRegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final PhantomTokenService phantomTokenService;
	private final UserRegistrationService userRegistrationService;

	public AuthController(PhantomTokenService phantomTokenService, UserRegistrationService userRegistrationService) {
		this.phantomTokenService = phantomTokenService;
		this.userRegistrationService = userRegistrationService;
	}

	@PostMapping("/token")
	public ResponseEntity<AuthResponse> token(@Valid @RequestBody AuthRequest request) {
		if (!StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
			return ResponseEntity.badRequest().body(new AuthResponse(null, null, null, 0, "username and password are required"));
		}

		return userRegistrationService.authenticate(request.getUsername(), request.getPassword())
			.map(user -> ResponseEntity.ok(phantomTokenService.generateToken(user.getEmail(), user.getRoles())))
			.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new AuthResponse(null, null, null, 0, "invalid credentials")));
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegistrationRequest request) {
		if (!StringUtils.hasText(request.getName()) || !StringUtils.hasText(request.getEmail()) || !StringUtils.hasText(request.getPassword())) {
			return ResponseEntity.badRequest().body(new AuthResponse(null, null, null, 0, "name, email and password are required"));
		}

		try {
			RegisteredUser user = userRegistrationService.register(request.getName(), request.getEmail(), request.getPassword());
			AuthResponse response = phantomTokenService.generateToken(user.getEmail(), user.getRoles());
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (IllegalStateException ex) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new AuthResponse(null, null, null, 0, ex.getMessage()));
		}
	}

	@PostMapping("/validate")
	public ResponseEntity<AuthResponse> validate(@RequestBody AuthRequest request) {
		if (!StringUtils.hasText(request.getOpaqueToken())) {
			return ResponseEntity.badRequest().body(new AuthResponse(null, null, null, 0, "opaqueToken is required"));
		}

		return phantomTokenService.validateOpaqueToken(request.getOpaqueToken())
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new AuthResponse(request.getOpaqueToken(), null, null, 0, "opaque token invalid or expired")));
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@RequestBody AuthRequest request) {
		if (!StringUtils.hasText(request.getOpaqueToken())) {
			return ResponseEntity.badRequest().body(new AuthResponse(null, null, null, 0, "opaqueToken is required"));
		}

		return phantomTokenService.refreshToken(request.getOpaqueToken())
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new AuthResponse(request.getOpaqueToken(), null, null, 0, "cannot refresh: token invalid or expired")));
	}
}