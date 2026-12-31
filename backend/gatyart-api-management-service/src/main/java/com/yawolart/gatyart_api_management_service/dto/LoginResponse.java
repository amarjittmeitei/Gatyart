package com.yawolart.gatyart_api_management_service.dto;

/** expiresIn is in seconds. organizationId is null for platform accounts. */
public record LoginResponse(String accessToken, String tokenType, long expiresIn, String username, String role,
		Long organizationId) {
}
