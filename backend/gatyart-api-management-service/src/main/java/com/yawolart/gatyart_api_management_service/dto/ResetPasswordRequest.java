package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
		@NotNull
		@Size(min = 12, message = "must be at least 12 characters")
		String password) {

	/** Keeps the password out of logs. */
	@Override
	public String toString() {
		return "ResetPasswordRequest[]";
	}

}
