package com.relatosdepapel.users_service.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.relatosdepapel.users_service.dto.RegisteredUser;
import com.relatosdepapel.users_service.model.UserAccount;
import com.relatosdepapel.users_service.repository.UserAccountRepository;

@Service
public class UserRegistrationService {

	private final UserAccountRepository userAccountRepository;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public UserRegistrationService(UserAccountRepository userAccountRepository) {
		this.userAccountRepository = userAccountRepository;
	}

	public RegisteredUser register(String name, String email, String password) {
		String normalizedEmail = normalizeEmail(email);
		if (userAccountRepository.existsByEmail(normalizedEmail)) {
			throw new IllegalStateException("Ya existe una cuenta con ese correo.");
		}

		UserAccount user = new UserAccount();
		user.setId(UUID.randomUUID().toString());
		user.setName(name.trim());
		user.setEmail(normalizedEmail);
		user.setPasswordHash(passwordEncoder.encode(password));
		user.setRoles("ROLE_USER");

		return toDto(userAccountRepository.save(user));
	}

	public Optional<RegisteredUser> authenticate(String email, String password) {
		return findEntityByEmail(email)
			.filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
			.map(this::toDto);
	}

	public Optional<RegisteredUser> findByEmail(String email) {
		return findEntityByEmail(email).map(this::toDto);
	}

	private Optional<UserAccount> findEntityByEmail(String email) {
		String normalizedEmail = normalizeEmail(email);
		return userAccountRepository.findByEmail(normalizedEmail);
	}

	private RegisteredUser toDto(UserAccount user) {
		RegisteredUser dto = new RegisteredUser();
		dto.setId(user.getId());
		dto.setName(user.getName());
		dto.setEmail(user.getEmail());
		dto.setPasswordHash(user.getPasswordHash());
		dto.setRoles(parseRoles(user.getRoles()));
		return dto;
	}

	private List<String> parseRoles(String roles) {
		if (roles == null || roles.isBlank()) {
			return List.of("ROLE_USER");
		}

		return List.of(roles.split(","));
	}

	private String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}
}