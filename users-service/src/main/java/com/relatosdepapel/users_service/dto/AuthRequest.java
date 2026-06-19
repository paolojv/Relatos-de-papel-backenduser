package com.relatosdepapel.users_service.dto;

import java.util.List;

public class AuthRequest {

	private String username;

	private String password;

	private String opaqueToken;

	private List<String> roles;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getOpaqueToken() {
		return opaqueToken;
	}

	public void setOpaqueToken(String opaqueToken) {
		this.opaqueToken = opaqueToken;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}
}