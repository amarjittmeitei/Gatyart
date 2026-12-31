package com.yawolart.gatyart_api_management_service.dto;

import java.time.Instant;

import com.yawolart.gatyart_api_management_service.model.ManagementUser;

public record OrganizationAdminResponse(Long id, Long organizationId, String username, boolean enabled,
		Instant createdAt) {

	public static OrganizationAdminResponse from(ManagementUser user) {
		return new OrganizationAdminResponse(user.getId(), user.getOrganizationId(), user.getUsername(),
				user.isEnabled(), user.getCreatedAt());
	}

}
