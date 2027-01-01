package com.yawolart.gatyart_api_management_service.model;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.yawolart.gatyart_api_management_service.dto.HeaderRule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Belongs to one route and is saved and deleted with it. An update replaces the rows. */
@Getter
@Entity
@Table(name = "route_header_rules")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RouteHeaderRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "route_pk", nullable = false, updatable = false)
	private ApiRoute route;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private HeaderDirection direction;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private HeaderAction action;

	@Column(nullable = false, length = 200)
	private String headerName;

	/** Null for REMOVE. */
	@Column(length = 2000)
	private String headerValue;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	RouteHeaderRule(ApiRoute route, HeaderRule rule) {
		this.route = route;
		this.direction = rule.direction();
		this.action = rule.action();
		this.headerName = rule.name();
		this.headerValue = rule.value();
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

}
