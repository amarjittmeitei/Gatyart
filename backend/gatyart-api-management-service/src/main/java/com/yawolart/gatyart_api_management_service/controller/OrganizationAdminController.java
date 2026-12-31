package com.yawolart.gatyart_api_management_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationAdminResponse;
import com.yawolart.gatyart_api_management_service.dto.ResetPasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.service.OrganizationAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** SecurityConfig allows only PLATFORM_ADMIN to call this path. */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/admin")
@RequiredArgsConstructor
public class OrganizationAdminController {

	private final OrganizationAdminService organizationAdminService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrganizationAdminResponse create(
			@PathVariable Long organizationId,
			@Valid @RequestBody CreateOrganizationAdminRequest request
	){
		return organizationAdminService.create(organizationId, request);
	}

	@GetMapping
	public OrganizationAdminResponse get(
			@PathVariable Long organizationId
	){
		return organizationAdminService.get(organizationId);
	}

	@PutMapping
	public OrganizationAdminResponse update(
			@PathVariable Long organizationId,
			@Valid @RequestBody UpdateOrganizationAdminRequest request
	){
		return organizationAdminService.update(organizationId, request);
	}

	@PutMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void resetPassword(
			@PathVariable Long organizationId,
			@Valid @RequestBody ResetPasswordRequest request
	){
		organizationAdminService.resetPassword(organizationId, request);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long organizationId) {
		organizationAdminService.delete(organizationId);
	}

}
