package com.yawolart.gatyart_api_management_service.dto;

import java.time.Instant;

import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;

public record OrganizationResponse(Long id, String name, String slug, OrganizationStatus status, Instant createdAt,
		Instant updatedAt) {

	public static OrganizationResponse from(Organization organization) {
		return new OrganizationResponse(organization.getId(), organization.getName(), organization.getSlug(),
				organization.getStatus(), organization.getCreatedAt(), organization.getUpdatedAt());
	}

}
