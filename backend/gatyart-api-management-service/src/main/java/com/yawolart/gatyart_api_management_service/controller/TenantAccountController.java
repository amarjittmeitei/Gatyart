package com.yawolart.gatyart_api_management_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yawolart.gatyart_api_management_service.dto.ChangePasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.RenameOrganizationRequest;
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

	@PutMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(
			@AuthenticationPrincipal Jwt token,
			@Valid @RequestBody ChangePasswordRequest request
	){
		tenantAccountService.changePassword(
				organizationId(token),
				token.getSubject(),
				request
		);
	}

	@PutMapping("/organization")
	public OrganizationResponse renameOrganization(
			@AuthenticationPrincipal Jwt token,
			@Valid @RequestBody RenameOrganizationRequest request
	){
		return tenantAccountService.renameOrganization(
				organizationId(token),
				token.getSubject(),
				request);
	}

	private Long organizationId(Jwt token) {
		return token.getClaim("organization_id");
	}

}
