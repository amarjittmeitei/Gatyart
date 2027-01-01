package com.yawolart.gatyart_api_management_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.dto.RouteVersionResponse;
import com.yawolart.gatyart_api_management_service.model.RouteChangeType;
import com.yawolart.gatyart_api_management_service.model.RouteConfigurationVersion;
import com.yawolart.gatyart_api_management_service.repository.RouteConfigurationVersionRepository;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteHistoryService {

	private final RouteConfigurationVersionRepository versions;

	private final JsonMapper jsonMapper;

	@Transactional(propagation = Propagation.MANDATORY)
	public void record(
			Long organizationId,
			long version,
			RouteChangeType changeType,
			ApiRouteResponse route
	){
		versions.save(new RouteConfigurationVersion(
				organizationId,
				route.routeId(),
				version,
				changeType,
				jsonMapper.writeValueAsString(route)
		));
	}

	/** Continues after a deleted route with the same routeId, because version numbers must be unique. */
	public long nextVersion(Long organizationId, String routeId) {
		Long latest = versions.findLatestVersion(organizationId, routeId);
		return latest == null ? 1 : latest + 1;
	}

	public Page<RouteVersionResponse> list(
			Long organizationId,
			String routeId,
			Pageable pageable) {
		return versions.findByOrganizationIdAndRouteId(
						organizationId,
						routeId,
						pageable)
				.map(RouteVersionResponse::from);
	}

}
