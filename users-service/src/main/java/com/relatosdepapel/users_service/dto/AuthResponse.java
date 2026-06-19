package com.relatosdepapel.users_service.dto;

public class AuthResponse {

	private String opaqueToken;
	private String jwt;
	private String tokenType;
	private long expiresInSeconds;
	private String message;

	public AuthResponse() {
	}

	public AuthResponse(String opaqueToken, String jwt, String tokenType, long expiresInSeconds, String message) {
		this.opaqueToken = opaqueToken;
		this.jwt = jwt;
		this.tokenType = tokenType;
		this.expiresInSeconds = expiresInSeconds;
		this.message = message;
	}

	public String getOpaqueToken() {
		return opaqueToken;
	}

	public void setOpaqueToken(String opaqueToken) {
		this.opaqueToken = opaqueToken;
	}

	public String getJwt() {
		return jwt;
	}

	public void setJwt(String jwt) {
		this.jwt = jwt;
	}

	public String getTokenType() {
		return tokenType;
	}

	public void setTokenType(String tokenType) {
		this.tokenType = tokenType;
	}

	public long getExpiresInSeconds() {
		return expiresInSeconds;
	}

	public void setExpiresInSeconds(long expiresInSeconds) {
		this.expiresInSeconds = expiresInSeconds;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}