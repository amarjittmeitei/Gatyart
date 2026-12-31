package com.yawolart.gatyart_api_management_service.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Getter
@Entity
@Table(name = "management_users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ManagementUser {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Null for platform accounts, which belong to no organization. */
	private Long organizationId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "role_id", nullable = false)
	private Role role;

	@Column(nullable = false, length = 100)
	private String username;

	@Column(nullable = false)
	private String passwordHash;

	@Column(nullable = false)
	private boolean enabled;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	public ManagementUser(Long organizationId, Role role, String username, String passwordHash) {
		this.organizationId = organizationId;
		this.role = role;
		this.username = username;
		this.passwordHash = passwordHash;
		this.enabled = true;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	public void update(String username, boolean enabled) {
		this.username = username;
		this.enabled = enabled;
		this.updatedAt = Instant.now();
	}

	public void changePassword(String passwordHash) {
		this.passwordHash = passwordHash;
		this.updatedAt = Instant.now();
	}

}
