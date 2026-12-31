package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrganizationAdminRequest(
		@NotNull
		@Pattern(regexp = "[A-Za-z0-9._@-]{3,100}",
				message = "must be 3 to 100 letters, digits or . _ @ -")
		String username,

		@NotNull
		@Size(min = 12, message = "must be at least 12 characters")
		String password) {

	/** Keeps the password out of logs. */
	@Override
	public String toString() {
		return "CreateOrganizationAdminRequest[username=" + username + "]";
	}

}
