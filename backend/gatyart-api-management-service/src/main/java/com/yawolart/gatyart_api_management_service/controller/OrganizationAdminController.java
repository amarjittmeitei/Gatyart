package com.yawolart.gatyart_api_management_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationAdminRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationAdminResponse;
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

}
