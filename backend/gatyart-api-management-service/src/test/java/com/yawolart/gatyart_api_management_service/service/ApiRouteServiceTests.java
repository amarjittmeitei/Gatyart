package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.ApiRouteRequest;
import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.model.ApiRoute;
import com.yawolart.gatyart_api_management_service.repository.ApiRouteRepository;

/** Needs no database. */
class ApiRouteServiceTests {

	private final ApiRouteRepository routes = mock(ApiRouteRepository.class);

	private final ApiRouteService service = new ApiRouteService(routes);

	@BeforeEach
	void setUp() {
		when(routes.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
		when(routes.findByOrganizationIdAndRouteId(7L, "orders"))
				.thenReturn(Optional.of(new ApiRoute(7L, request("orders", "GET", "POST"))));
	}

	@Test
	void createsRoute() {
		ApiRouteResponse created = service.create(7L, request("orders", "POST", "GET"));

		assertThat(created.allowedMethods()).containsExactly("GET", "POST");
		assertThat(created.targetPathPrefix()).isEmpty();
		assertThat(created.configurationVersion()).isEqualTo(1);
	}

	@Test
	void updateReplacesMethods() {
		ApiRouteResponse updated = service.update(7L, "orders", request("orders", "GET", "DELETE"));

		assertThat(updated.allowedMethods()).containsExactly("DELETE", "GET");
	}

	@Test
	void routeIdCannotChange() {
		assertRejected(HttpStatus.BAD_REQUEST, () -> service.update(7L, "orders", request("renamed", "GET")));
	}

	@Test
	void anotherOrganizationsRouteIsNotFound() {
		when(routes.findByOrganizationIdAndRouteId(8L, "orders")).thenReturn(Optional.empty());

		assertRejected(HttpStatus.NOT_FOUND, () -> service.get(8L, "orders"));
		assertRejected(HttpStatus.NOT_FOUND, () -> service.update(8L, "orders", request("orders", "GET")));
		assertRejected(HttpStatus.NOT_FOUND, () -> service.delete(8L, "orders"));
	}

	@Test
	void duplicateIsConflict() {
		when(routes.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

		assertRejected(HttpStatus.CONFLICT, () -> service.create(7L, request("orders", "GET")));
	}

	private ApiRouteRequest request(String routeId, String... methods) {
		return new ApiRouteRequest(routeId, "Orders", "/orders/**", "http://orders:8080", null, Set.of(methods), null,
				3000, false, true);
	}

	private void assertRejected(HttpStatus expected, ThrowingCallable call) {
		assertThatExceptionOfType(ResponseStatusException.class).isThrownBy(call)
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(expected));
	}

}
