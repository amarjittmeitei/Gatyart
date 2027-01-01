package com.yawolart.gatyart_api_management_service.model;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A full copy of a route's settings at one version. Rows are only ever added. */
@Getter
@Entity
@Table(name = "route_configuration_versions")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RouteConfigurationVersion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long organizationId;

	@Column(nullable = false, length = 100)
	private String routeId;

	@Column(nullable = false)
	private long versionNumber;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 30)
	private RouteChangeType changeType;

	/** The route as JSON. */
	@Column(nullable = false, columnDefinition = "LONGTEXT")
	private String configurationSnapshot;

	@Column(nullable = false)
	private Instant createdAt;

	public RouteConfigurationVersion(
			Long organizationId,
			String routeId,
			long versionNumber,
			RouteChangeType changeType,
			String configurationSnapshot) {
		this.organizationId = organizationId;
		this.routeId = routeId;
		this.versionNumber = versionNumber;
		this.changeType = changeType;
		this.configurationSnapshot = configurationSnapshot;
		this.createdAt = Instant.now();
	}

}
