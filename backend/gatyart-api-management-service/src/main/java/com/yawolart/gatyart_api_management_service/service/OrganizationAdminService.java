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
import com.yawolart.gatyart_api_management_service.model.ManagementUser;
import com.yawolart.gatyart_api_management_service.model.Role;
import com.yawolart.gatyart_api_management_service.repository.ManagementUserRepository;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import com.yawolart.gatyart_api_management_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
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
		if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The password must be at most 72 bytes long");
		}
		if (organizations.findByIdAndDeletedAtIsNull(organizationId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Organization " + organizationId + " was not found");
		}
		if (users.existsByOrganizationId(organizationId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This organization already has an admin");
		}
		Role role = roles.findByName(ADMIN_ROLE)
				.orElseThrow(() -> new IllegalStateException("Role " + ADMIN_ROLE + " is missing from the database"));
		ManagementUser admin = new ManagementUser(organizationId, role, request.username(),
				passwordEncoder.encode(request.password()));
		try {
			return OrganizationAdminResponse.from(users.saveAndFlush(admin));
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken", ex);
		}
	}

}
