package com.yawolart.gatyart_api_management_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yawolart.gatyart_api_management_service.dto.ChangePasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.RenameOrganizationRequest;
import com.yawolart.gatyart_api_management_service.model.AuditAction;
import com.yawolart.gatyart_api_management_service.service.AuditService;
import com.yawolart.gatyart_api_management_service.service.TenantAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * SecurityConfig allows only TENANT_ADMIN to call this path. The organization comes from the
 * signed token, never from the request, so one tenant cannot reach another.
 */
@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
public class TenantAccountController {

	private final TenantAccountService tenantAccountService;

	private final AuditService auditService;

	@PutMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(
			@AuthenticationPrincipal Jwt token,
			@Valid @RequestBody ChangePasswordRequest request
	){
		auditService.run(token, AuditAction.CHANGE_PASSWORD, token.getSubject(), null,
				() -> tenantAccountService.changePassword(
						organizationId(token),
						token.getSubject(),
						request
				));
	}

	@GetMapping("/organization")
	public OrganizationResponse getOrganization(@AuthenticationPrincipal Jwt token) {
		return tenantAccountService.getOrganization(organizationId(token), token.getSubject());
	}

	@PutMapping("/organization")
	public OrganizationResponse renameOrganization(
			@AuthenticationPrincipal Jwt token,
			@Valid @RequestBody RenameOrganizationRequest request
	){
		return auditService.call(
				token,
				AuditAction.RENAME_ORGANIZATION,
				String.valueOf(organizationId(token)),
				"New name: " + request.name(),
				() -> tenantAccountService.renameOrganization(
						organizationId(token),
						token.getSubject(),
						request));
	}

	private Long organizationId(Jwt token) {
		return token.getClaim("organization_id");
	}

}
