package com.yawolart.gatyart_api_management_service.dto;

import com.yawolart.gatyart_api_management_service.model.HeaderAction;
import com.yawolart.gatyart_api_management_service.model.HeaderDirection;
import com.yawolart.gatyart_api_management_service.model.RouteHeaderRule;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Used in both requests and responses. Leave value out for REMOVE. */
public record HeaderRule(
		@NotNull
		HeaderDirection direction,

		@NotNull
		HeaderAction action,

		@NotNull @Size(max = 200)
		@Pattern(regexp = "[A-Za-z0-9_-]+", message = "must be letters, digits, hyphens or underscores")
		String name,

		// A line break here would let someone add headers of their own
		@Size(max = 2000)
		@Pattern(regexp = "[\\x20-\\x7E]*", message = "must be plain text without line breaks")
		String value) {

	public static HeaderRule from(RouteHeaderRule rule) {
		return new HeaderRule(rule.getDirection(),
				rule.getAction(),
				rule.getHeaderName(),
				rule.getHeaderValue());
	}

}
