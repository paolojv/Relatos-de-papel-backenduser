package com.relatosdepapel.users_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.relatosdepapel.users_service.model.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, String> {

	Optional<UserAccount> findByEmail(String email);

	boolean existsByEmail(String email);
}