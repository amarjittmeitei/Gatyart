package com.yawolart.gatyart_api_management_service.dto;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import com.yawolart.gatyart_api_management_service.model.ApiRoute;

public record ApiRouteResponse(
		String routeId,
		String name,
		String pathPattern,
		String targetBaseUrl,
		String targetPathPrefix,
		List<String> allowedMethods,
		Integer requestsPerMinute,
		int responseTimeoutMs,
		boolean idempotencyEnabled,
		boolean active,
		List<HeaderRule> headerRules,
		long configurationVersion,
		Instant createdAt,
		Instant updatedAt) {

	public static ApiRouteResponse from(ApiRoute route) {
		return new ApiRouteResponse(
				route.getRouteId(),
				route.getName(),
				route.getPathPattern(),
				route.getTargetBaseUrl(),
				route.getTargetPathPrefix(),
				route.getAllowedMethods().stream().sorted().toList(),
				route.getRequestsPerMinute(),
				route.getResponseTimeoutMs(),
				route.isIdempotencyEnabled(),
				route.isActive(),
				route.getHeaderRules().stream()
						.map(HeaderRule::from)
						.sorted(Comparator.comparing(HeaderRule::direction).thenComparing(HeaderRule::name))
						.toList(),
				route.getConfigurationVersion(),
				route.getCreatedAt(),
				route.getUpdatedAt());
	}

}
