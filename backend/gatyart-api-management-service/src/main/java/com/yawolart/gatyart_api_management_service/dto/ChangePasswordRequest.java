package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
		@NotBlank String oldPassword,

		@NotNull
		@Size(min = 12, message = "must be at least 12 characters")
		String newPassword) {

	/** Keeps the passwords out of logs. */
	@Override
	public String toString() {
		return "ChangePasswordRequest[]";
	}

}
