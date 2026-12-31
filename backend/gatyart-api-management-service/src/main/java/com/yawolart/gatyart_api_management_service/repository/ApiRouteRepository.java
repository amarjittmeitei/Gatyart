package com.yawolart.gatyart_api_management_service.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.yawolart.gatyart_api_management_service.model.ApiRoute;

/** Every lookup includes the organization, so one tenant can never reach another tenant's route. */
public interface ApiRouteRepository extends JpaRepository<ApiRoute, Long> {

	Page<ApiRoute> findByOrganizationId(Long organizationId, Pageable pageable);

	Optional<ApiRoute> findByOrganizationIdAndRouteId(Long organizationId, String routeId);

}
