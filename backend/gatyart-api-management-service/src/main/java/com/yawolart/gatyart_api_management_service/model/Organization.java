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

@Getter
@Entity
@Table(name = "organizations")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Organization {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String name;

	/** Short identifier for URLs. It never changes after creation. */
	@Column(nullable = false, updatable = false, length = 100)
	private String slug;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private OrganizationStatus status;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	/** Set when the organization is deleted. The row stays because routes and audit records refer to it. */
	private Instant deletedAt;

	public Organization(String name, String slug) {
		this.name = name;
		this.slug = slug;
		this.status = OrganizationStatus.ACTIVE;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	public void update(String name, OrganizationStatus status) {
		this.name = name;
		this.status = status;
		this.updatedAt = Instant.now();
	}

	public void delete() {
		this.deletedAt = Instant.now();
		this.updatedAt = this.deletedAt;
	}

}
