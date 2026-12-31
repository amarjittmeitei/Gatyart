package com.yawolart.gatyart_api_management_service.dto;

import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrganizationRequest(
		@NotBlank @Size(max = 150) String name,
		@NotNull OrganizationStatus status) {
}
