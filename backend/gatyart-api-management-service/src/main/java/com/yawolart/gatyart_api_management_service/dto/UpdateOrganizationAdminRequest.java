package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateOrganizationAdminRequest(
		@NotNull
		@Pattern(regexp = CreateOrganizationAdminRequest.USERNAME,
				message = CreateOrganizationAdminRequest.USERNAME_MESSAGE)
		String username,

		@NotNull Boolean enabled) {
}
