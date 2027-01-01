package com.yawolart.gatyart_api_management_service.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonRawValue;

import com.yawolart.gatyart_api_management_service.model.RouteChangeType;
import com.yawolart.gatyart_api_management_service.model.RouteConfigurationVersion;

public record RouteVersionResponse(
		long version,
		RouteChangeType changeType,
		Instant createdAt,
		@JsonRawValue
		String configuration) {

	public static RouteVersionResponse from(RouteConfigurationVersion version){
		return new RouteVersionResponse(
				version.getVersionNumber(),
				version.getChangeType(),
				version.getCreatedAt(),
				version.getConfigurationSnapshot());
	}

}
