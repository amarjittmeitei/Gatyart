package com.yawolart.gatyart_api_management_service.dto;

import java.util.List;
import java.util.Set;

import com.yawolart.gatyart_api_management_service.helper.HttpBaseUrl;
import com.yawolart.gatyart_api_management_service.helper.ValidHeaderRules;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** targetPathPrefix may be left out. requestsPerMinute may be left out, which means no limit.
 * headerRules may be left out, which means no rules. */
public record ApiRouteRequest(
		@NotNull @Size(max = 100)
		@Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*",
				message = "must be lowercase letters and digits, separated by single hyphens")
		String routeId,

		@NotBlank @Size(max = 200)
		String name,

		@NotNull @Size(max = 500)
		@Pattern(regexp = ApiRouteRequest.PATH_PATTERN,
				message = "must look like /orders, /orders/{id}, /orders/* or /orders/**")
		String pathPattern,

		@NotNull @Size(max = 1000) @HttpBaseUrl String targetBaseUrl,

		@Size(max = 500)
		@Pattern(regexp = ApiRouteRequest.PATH_PREFIX,
				message = "must be empty or look like /v1/orders, with no trailing slash")
		String targetPathPrefix,

		@NotEmpty
		Set<@NotNull @Pattern(regexp = "GET|HEAD|POST|PUT|PATCH|DELETE|OPTIONS",
				message = "must be GET, HEAD, POST, PUT, PATCH, DELETE or OPTIONS") String> allowedMethods,

		@Min(1) @Max(1_000_000) Integer requestsPerMinute,

		@NotNull @Min(100) @Max(60_000) Integer responseTimeoutMs,

		@NotNull Boolean idempotencyEnabled,

		@NotNull Boolean active,

		@Size(max = 50) @ValidHeaderRules
		List<@NotNull @Valid HeaderRule> headerRules) {

	/** One plain path segment that is not "." or "..", which could climb out of the intended path. */
	private static final String SEGMENT = "(?!\\.{1,2}(?:/|$))[A-Za-z0-9._~-]+";

	static final String PATH_PREFIX = "(?:/" + SEGMENT + ")*";

	/** Segments may also be * or {name}, and ** may come last. */
	static final String PATH_PATTERN = "/|(?=/)(?:/(?:" + SEGMENT + "|\\*|\\{[A-Za-z][A-Za-z0-9]*\\}))*(?:/\\*\\*)?";

}
