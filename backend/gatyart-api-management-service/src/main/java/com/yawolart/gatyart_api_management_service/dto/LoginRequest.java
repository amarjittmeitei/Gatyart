package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank @Size(max = 100) String username,
		@NotBlank String password) {

	/** Keeps the password out of logs. */
	@Override
	public String toString() {
		return "LoginRequest[username=" + username + "]";
	}

}
