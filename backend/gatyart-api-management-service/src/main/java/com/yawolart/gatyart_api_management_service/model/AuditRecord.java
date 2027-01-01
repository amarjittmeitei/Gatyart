package com.yawolart.gatyart_api_management_service.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One attempted change. Records are only ever added, never edited, so there are no setters. */
@Getter
@Builder
@Entity
@Table(name = "control_plane_audit_records")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AuditRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long organizationId;

	@Column(nullable = false, length = 100)
	private String actor;

	@Column(nullable = false, length = 100)
	private String action;

	@Column(nullable = false, length = 100)
	private String resourceType;

	@Column(nullable = false, length = 100)
	private String resourceId;

	@Column(length = 100)
	private String correlationId;

	@Column(nullable = false)
	private long durationMs;

	/** SUCCESS or FAILURE. */
	@Column(nullable = false, length = 20)
	private String result;

	@Column(length = 2000)
	private String details;

	@Column(nullable = false)
	private Instant createdAt;

}
