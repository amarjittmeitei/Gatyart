package com.yawolart.gatyart_api_management_service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.yawolart.gatyart_api_management_service.model.RouteConfigurationVersion;

public interface RouteConfigurationVersionRepository extends JpaRepository<RouteConfigurationVersion, Long> {

	Page<RouteConfigurationVersion> findByOrganizationIdAndRouteId(Long organizationId, String routeId,
			Pageable pageable);

	/** Null when this routeId has no history. */
	@Query("""
			select max(v.versionNumber) from RouteConfigurationVersion v
			where v.organizationId = :organizationId and v.routeId = :routeId""")
	Long findLatestVersion(@Param("organizationId") Long organizationId, @Param("routeId") String routeId);

}
