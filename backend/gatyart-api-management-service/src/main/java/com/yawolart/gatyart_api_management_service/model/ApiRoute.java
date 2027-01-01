package com.yawolart.gatyart_api_management_service.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.BatchSize;

import com.yawolart.gatyart_api_management_service.dto.ApiRouteRequest;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "api_routes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ApiRoute {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, updatable = false)
	private Long organizationId;

	/** Name used in URLs, unique within the organization. It never changes after creation. */
	@Column(nullable = false, updatable = false, length = 100)
	private String routeId;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false, length = 500)
	private String pathPattern;

	@Column(nullable = false, length = 1000)
	private String targetBaseUrl;

	@Column(nullable = false, length = 500)
	private String targetPathPrefix;

	@BatchSize(size = 100)
	@ElementCollection
	@CollectionTable(name = "route_allowed_methods", joinColumns = @JoinColumn(name = "route_pk"))
	@Column(name = "http_method", nullable = false, length = 10)
	private Set<String> allowedMethods = new HashSet<>();

	@BatchSize(size = 100)
	@OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<RouteHeaderRule> headerRules = new ArrayList<>();

	/** Null means no limit. */
	private Integer requestsPerMinute;

	@Column(nullable = false)
	private int responseTimeoutMs;

	@Column(nullable = false)
	private boolean idempotencyEnabled;

	@Column(nullable = false)
	private boolean active;

	/** Hibernate adds 1 on every update, and rejects an update based on an older version. */
	@Version
	@Column(nullable = false)
	private long configurationVersion;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	/** firstVersion is 1, or higher when a deleted route with the same routeId is being replaced. */
	public ApiRoute(Long organizationId, ApiRouteRequest request, long firstVersion) {
		this.organizationId = organizationId;
		this.routeId = request.routeId();
		this.configurationVersion = firstVersion;
		this.createdAt = Instant.now();
		update(request);
	}

	public void update(ApiRouteRequest request) {
		this.name = request.name();
		this.pathPattern = request.pathPattern();
		this.targetBaseUrl = request.targetBaseUrl();
		this.targetPathPrefix = request.targetPathPrefix() == null ? "" : request.targetPathPrefix();
		this.allowedMethods.retainAll(request.allowedMethods());
		this.allowedMethods.addAll(request.allowedMethods());
		this.requestsPerMinute = request.requestsPerMinute();
		this.responseTimeoutMs = request.responseTimeoutMs();
		this.idempotencyEnabled = request.idempotencyEnabled();
		this.active = request.active();
		this.updatedAt = Instant.now();
		this.headerRules.clear();
		if (request.headerRules() != null) {
			request.headerRules().forEach(rule -> this.headerRules.add(new RouteHeaderRule(this, rule)));
		}
	}

}
