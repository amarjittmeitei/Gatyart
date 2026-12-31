package com.yawolart.gatyart_api_management_service.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.yawolart.gatyart_api_management_service.model.Organization;

/** Use these methods rather than findById and findAll, which also return deleted organizations. */
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

	Optional<Organization> findByIdAndDeletedAtIsNull(Long id);

	Page<Organization> findByDeletedAtIsNull(Pageable pageable);

}
