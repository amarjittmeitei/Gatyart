package com.yawolart.gatyart_api_management_service.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.ApiRouteRequest;
import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.dto.RouteVersionResponse;
import com.yawolart.gatyart_api_management_service.model.ApiRoute;
import com.yawolart.gatyart_api_management_service.model.RouteChangeType;
import com.yawolart.gatyart_api_management_service.repository.ApiRouteRepository;
import lombok.RequiredArgsConstructor;

/** organizationId always comes from the caller's token. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiRouteService {

	private final ApiRouteRepository routes;

	private final RouteHistoryService routeHistoryService;

	@Transactional
	public ApiRouteResponse create(
			Long organizationId,
			ApiRouteRequest request
	){
		long version = routeHistoryService.nextVersion(organizationId, request.routeId());
		ApiRouteResponse created = save(new ApiRoute(organizationId, request, version));
		routeHistoryService.record(organizationId, created.configurationVersion(), RouteChangeType.CREATED, created);
		return created;
	}

	public Page<ApiRouteResponse> list(
			Long organizationId,
			Pageable pageable
	){
		return routes.findByOrganizationId(organizationId,pageable)
				.map(ApiRouteResponse::from);
	}

	public ApiRouteResponse get(Long organizationId, String routeId) {
		return ApiRouteResponse.from(find(organizationId, routeId));
	}

	@Transactional
	public ApiRouteResponse update(Long organizationId, String routeId, ApiRouteRequest request) {
		ApiRoute route = find(organizationId, routeId);
		if (!route.getRouteId().equals(request.routeId())) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"The routeId of a route cannot be changed");
		}
		route.update(request);
		ApiRouteResponse updated = save(route);
		routeHistoryService.record(organizationId, updated.configurationVersion(), RouteChangeType.UPDATED, updated);
		return updated;
	}

	@Transactional
	public void delete(Long organizationId, String routeId) {
		ApiRoute route = find(organizationId, routeId);
		ApiRouteResponse deleted = ApiRouteResponse.from(route);
		try {
			routes.delete(route);
			routes.flush();
		}
		catch (OptimisticLockingFailureException ex) {
			throw changedBySomeoneElse(ex);
		}
		// Deleting counts as a version too, and keeps the last settings
		routeHistoryService.record(organizationId, deleted.configurationVersion() + 1, RouteChangeType.DELETED,
				deleted);
	}

	/** Also works for deleted routes. */
	public Page<RouteVersionResponse> history(Long organizationId, String routeId, Pageable pageable) {
		return routeHistoryService.list(organizationId, routeId, pageable);
	}

	private ApiRouteResponse save(ApiRoute route) {
		try {
			// An existing route is already tracked by Hibernate. Saving it again would copy its header rules
			if (route.getId() == null) {
				routes.save(route);
			}
			routes.flush();
			return ApiRouteResponse.from(route);
		}
		catch (OptimisticLockingFailureException ex) {
			throw changedBySomeoneElse(ex);
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Route '" + route.getRouteId() + "' already exists", ex
			);
		}
	}

	private ResponseStatusException changedBySomeoneElse(OptimisticLockingFailureException ex) {
		return new ResponseStatusException(HttpStatus.CONFLICT,
				"This route was changed by someone else. Reload it and try again", ex);
	}

	private ApiRoute find(Long organizationId, String routeId) {
		return routes.findByOrganizationIdAndRouteId(organizationId, routeId)
				.orElseThrow(
					() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND,
							"Route '" + routeId + "' was not found")
				);
	}

}
