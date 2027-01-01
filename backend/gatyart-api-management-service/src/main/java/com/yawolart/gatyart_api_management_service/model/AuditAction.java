package com.yawolart.gatyart_api_management_service.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Saved by name in the audit table, so do not rename these. */
@Getter
@RequiredArgsConstructor
public enum AuditAction {

	CHANGE_PASSWORD("MANAGEMENT_USER"),
	RENAME_ORGANIZATION("ORGANIZATION"),
	CREATE_ROUTE("API_ROUTE"),
	UPDATE_ROUTE("API_ROUTE"),
	DELETE_ROUTE("API_ROUTE");

	private final String resourceType;

}
