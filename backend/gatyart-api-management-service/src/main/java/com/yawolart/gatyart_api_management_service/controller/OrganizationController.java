package com.yawolart.gatyart_api_management_service.controller;

import java.net.URI;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.service.OrganizationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

/** SecurityConfig allows only PLATFORM_ADMIN to call this path. */
@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
public class OrganizationController {

	private final OrganizationService organizationService;

	@PostMapping
	public ResponseEntity<OrganizationResponse> create(
			@Valid @RequestBody CreateOrganizationRequest request
	){
		OrganizationResponse created = organizationService.create(request);
		return ResponseEntity.created(URI.create("/api/v1/organizations/" + created.id())).body(created);
	}

	@GetMapping
	public PagedModel<OrganizationResponse> list(
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
	){
		return new PagedModel<>(organizationService.list(PageRequest.of(page, size, Sort.by("name"))));
	}

	@GetMapping("/{id}")
	public OrganizationResponse get(@PathVariable Long id) {
		return organizationService.get(id);
	}

	@PutMapping("/{id}")
	public OrganizationResponse update(
			@PathVariable Long id,
			@Valid @RequestBody UpdateOrganizationRequest request
	){
		return organizationService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id){
		organizationService.delete(id);
	}

}
