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
import com.yawolart.gatyart_api_management_service.model.ApiRoute;
import com.yawolart.gatyart_api_management_service.repository.ApiRouteRepository;
import lombok.RequiredArgsConstructor;

/** organizationId always comes from the caller's token. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiRouteService {

	private final ApiRouteRepository routes;

	@Transactional
	public ApiRouteResponse create(
			Long organizationId,
			ApiRouteRequest request
	){
		return save(new ApiRoute(organizationId, request));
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
		return save(route);
	}

	@Transactional
	public void delete(Long organizationId, String routeId) {
		routes.delete(find(organizationId, routeId));
	}

	private ApiRouteResponse save(ApiRoute route) {
		try {
			return ApiRouteResponse.from(routes.saveAndFlush(route));
		}
		catch (OptimisticLockingFailureException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"This route was changed by someone else. Reload it and try again",
					ex
			);
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Route '" + route.getRouteId() + "' already exists", ex
			);
		}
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
