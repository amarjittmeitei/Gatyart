package com.yawolart.gatyart_api_management_service.service;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationAdminResponse;
import com.yawolart.gatyart_api_management_service.dto.ResetPasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Role;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import com.yawolart.gatyart_api_management_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationAdminService {

	private static final String ADMIN_ROLE = "TENANT_ADMIN";
	private static final int BCRYPT_MAX_BYTES = 72;
	private final OrganizationRepository organizations;
	private final ManagementUserRepository users;
	private final RoleRepository roles;
	private final PasswordEncoder passwordEncoder;

	/** The database allows one admin per organization (uk_management_users_organization). */
	@Transactional
	public OrganizationAdminResponse create(Long organizationId, CreateOrganizationAdminRequest request) {
		requireOrganization(organizationId);
		if (users.existsByOrganizationId(organizationId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This organization already has an admin");
		}
		Role role = roles.findByName(ADMIN_ROLE)
				.orElseThrow(() -> new IllegalStateException("Role " + ADMIN_ROLE + " is missing from the database"));
		return save(new ManagementUser(organizationId, role, request.username(), hash(request.password())));
	}

	public OrganizationAdminResponse get(Long organizationId) {
		return OrganizationAdminResponse.from(findAdmin(organizationId));
	}

	@Transactional
	public OrganizationAdminResponse update(Long organizationId, UpdateOrganizationAdminRequest request) {
		ManagementUser admin = findAdmin(organizationId);
		admin.update(request.username(), request.enabled());
		return save(admin);
	}

	@Transactional
	public void resetPassword(Long organizationId, ResetPasswordRequest request) {
		findAdmin(organizationId).changePassword(hash(request.password())); // saved when the transaction commits
	}

	/** Removes the row, so the organization can be given a new admin. */
	@Transactional
	public void delete(Long organizationId) {
		users.delete(findAdmin(organizationId));
	}

	private OrganizationAdminResponse save(ManagementUser admin) {
		try {
			return OrganizationAdminResponse.from(users.saveAndFlush(admin));
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"This username is already taken",
					ex);
		}
	}

	private String hash(String password) {
		if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"The password must be at most 72 bytes long");
		}
		return passwordEncoder.encode(password);
	}

	private ManagementUser findAdmin(Long organizationId) {
		requireOrganization(organizationId);
		return users.findByOrganizationId(organizationId).orElseThrow(
				() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"This organization has no admin"));
	}

	private void requireOrganization(Long organizationId) {
		if (organizations.findByIdAndDeletedAtIsNull(organizationId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Organization " + organizationId + " was not found");
		}
	}

}
