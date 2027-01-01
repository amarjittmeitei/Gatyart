package com.yawolart.gatyart_api_management_service.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.ChangePasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.RenameOrganizationRequest;
import com.yawolart.gatyart_api_management_service.dto.ResetPasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;

/** What a tenant admin may do for themselves. organizationId and username come from their token. */
@Service
@RequiredArgsConstructor
public class TenantAccountService {

	private final ManagementUserRepository users;
	private final OrganizationRepository organizations;
	private final OrganizationAdminService organizationAdminService;
	private final OrganizationService organizationService;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public void changePassword(
			Long organizationId,
			String username,
			ChangePasswordRequest request) {
		requireActiveOrganization(organizationId);
		ManagementUser admin = requireActiveAdmin(organizationId, username);
		if (!passwordEncoder.matches(request.oldPassword(), admin.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The old password is incorrect");
		}
		organizationAdminService.resetPassword(organizationId, new ResetPasswordRequest(request.newPassword()));
	}

	public OrganizationResponse getOrganization(Long organizationId, String username) {
		requireActive(organizationId, username);
		return organizationService.get(organizationId);
	}

	@Transactional
	public OrganizationResponse renameOrganization(Long organizationId, String username,
			RenameOrganizationRequest request) {
		Organization organization = requireActiveOrganization(organizationId);
		requireActiveAdmin(organizationId, username);
		return organizationService.update(organizationId,
				new UpdateOrganizationRequest(request.name(), organization.getStatus()));
	}

	/** For other tenant endpoints: rejects accounts that were blocked after their token was issued. */
	public void requireActive(Long organizationId, String username) {
		requireActiveOrganization(organizationId);
		requireActiveAdmin(organizationId, username);
	}

	/** A token outlives a disabled or deleted account by up to an hour, so check the database too. */
	private ManagementUser requireActiveAdmin(Long organizationId, String username) {
		return users.findByOrganizationId(organizationId)
				.filter(admin -> admin.isEnabled() && admin.getUsername().equals(username))
				.orElseThrow(this::accountInactive);
	}

	private Organization requireActiveOrganization(Long organizationId) {
		if (organizationId == null) {
			throw accountInactive();
		}
		return organizations.findByIdAndDeletedAtIsNull(organizationId)
				.filter(organization -> organization.getStatus() == OrganizationStatus.ACTIVE)
				.orElseThrow(this::accountInactive);
	}

	private ResponseStatusException accountInactive() {
		return new ResponseStatusException(
				HttpStatus.UNAUTHORIZED,
				"This login is no longer valid. Log in again");
	}

}
