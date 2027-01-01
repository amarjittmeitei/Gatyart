package com.yawolart.gatyart_api_management_service.controller;

import java.net.URI;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

import com.yawolart.gatyart_api_management_service.dto.ApiRouteRequest;
import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.dto.RouteVersionResponse;
import com.yawolart.gatyart_api_management_service.model.AuditAction;
import com.yawolart.gatyart_api_management_service.service.ApiRouteService;
import com.yawolart.gatyart_api_management_service.service.AuditService;
import com.yawolart.gatyart_api_management_service.service.TenantAccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

/** SecurityConfig allows only TENANT_ADMIN to call this path. */
@RestController
@RequestMapping("/api/v1/me/routes")
@RequiredArgsConstructor
public class ApiRouteController {

	private final ApiRouteService apiRouteService;
	private final TenantAccountService tenantAccountService;
	private final AuditService auditService;

	@PostMapping
	public ResponseEntity<ApiRouteResponse> create(
			@AuthenticationPrincipal Jwt token,
			@Valid @RequestBody ApiRouteRequest request
	){
		ApiRouteResponse created = auditService.call(
				token,
				AuditAction.CREATE_ROUTE,
				request.routeId(),
				summary(request),
				() -> apiRouteService.create(activeOrganizationId(token),
						request));
		return ResponseEntity.created(URI.create("/api/v1/me/routes/" + created.routeId())).body(created);
	}

	@GetMapping
	public PagedModel<ApiRouteResponse> list(
			@AuthenticationPrincipal Jwt token,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
	){
		return new PagedModel<>(
				apiRouteService.list(activeOrganizationId(token),
						PageRequest.of(page, size, Sort.by("routeId"))));
	}

	@GetMapping("/{routeId}")
	public ApiRouteResponse get(
			@AuthenticationPrincipal Jwt token,
			@PathVariable String routeId) {
		return apiRouteService.get(activeOrganizationId(token), routeId);
	}

	@PutMapping("/{routeId}")
	public ApiRouteResponse update(
			@AuthenticationPrincipal Jwt token,
			@PathVariable String routeId,
			@Valid @RequestBody ApiRouteRequest request
	){
		return auditService.call(
				token,
				AuditAction.UPDATE_ROUTE,
				routeId,
				summary(request),
				() -> apiRouteService.update(activeOrganizationId(token), routeId, request));
	}

	@DeleteMapping("/{routeId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(
			@AuthenticationPrincipal Jwt token,
			@PathVariable String routeId) {
		auditService.run(
				token,
				AuditAction.DELETE_ROUTE,
				routeId,
				null,
				() -> apiRouteService.delete(activeOrganizationId(token), routeId));
	}

	/** Newest first. Also works for deleted routes. */
	@GetMapping("/{routeId}/versions")
	public PagedModel<RouteVersionResponse> history(
			@AuthenticationPrincipal Jwt token,
			@PathVariable String routeId,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
	){
		return new PagedModel<>(apiRouteService.history(activeOrganizationId(token), routeId,
				PageRequest.of(page, size, Sort.by("versionNumber").descending())));
	}

	private String summary(ApiRouteRequest request) {
		return request.pathPattern() + " -> " + request.targetBaseUrl() + ", active=" + request.active();
	}

	/** The organization comes from the signed token, never from the request. */
	private Long activeOrganizationId(Jwt token) {
		Long organizationId = token.getClaim("organization_id");
		tenantAccountService.requireActive(organizationId, token.getSubject());
		return organizationId;
	}

}
