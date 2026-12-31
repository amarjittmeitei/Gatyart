package com.yawolart.gatyart_api_management_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(
		@NotBlank @Size(max = 150)
		String name,

		@NotNull @Size(min = 2, max = 100)
		@Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*",
				message = "must be lowercase letters and digits, separated by single hyphens")
		String slug) {
}
