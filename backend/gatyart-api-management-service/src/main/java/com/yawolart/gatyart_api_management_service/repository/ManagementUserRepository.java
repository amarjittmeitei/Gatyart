package com.yawolart.gatyart_api_management_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.yawolart.gatyart_api_management_service.model.ManagementUser;

public interface ManagementUserRepository extends JpaRepository<ManagementUser, Long> {

	@EntityGraph(attributePaths = "role")
	Optional<ManagementUser> findByUsername(String username);

	Optional<ManagementUser> findByOrganizationId(Long organizationId);

	boolean existsByOrganizationId(Long organizationId);

}
