package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.dto.RouteVersionResponse;
import com.yawolart.gatyart_api_management_service.model.RouteChangeType;
import com.yawolart.gatyart_api_management_service.model.RouteConfigurationVersion;
import com.yawolart.gatyart_api_management_service.repository.RouteConfigurationVersionRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Needs no database. */
class RouteHistoryServiceTests {

	private final RouteConfigurationVersionRepository versions = mock(RouteConfigurationVersionRepository.class);

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	private final RouteHistoryService service = new RouteHistoryService(versions, jsonMapper);

	@Test
	void savesRouteAsJsonAndReturnsItAsJson() {
		service.record(7L, 2, RouteChangeType.UPDATED, new ApiRouteResponse("orders", "Orders", "/orders/**",
				"http://orders:8080", "", List.of("GET"), null, 3000, false, true, List.of(), 2, Instant.EPOCH, Instant.EPOCH));

		ArgumentCaptor<RouteConfigurationVersion> saved = ArgumentCaptor.forClass(RouteConfigurationVersion.class);
		verify(versions).save(saved.capture());
		assertThat(saved.getValue().getOrganizationId()).isEqualTo(7L);
		assertThat(saved.getValue().getRouteId()).isEqualTo("orders");
		assertThat(saved.getValue().getVersionNumber()).isEqualTo(2);

		JsonNode response = jsonMapper
				.readTree(jsonMapper.writeValueAsString(RouteVersionResponse.from(saved.getValue())));
		assertThat(response.get("configuration").get("targetBaseUrl").asString()).isEqualTo("http://orders:8080");
	}

	@Test
	void numberingStartsAtOneAndContinuesAfterHistory() {
		when(versions.findLatestVersion(7L, "new-route")).thenReturn(null);
		when(versions.findLatestVersion(7L, "orders")).thenReturn(5L);

		assertThat(service.nextVersion(7L, "new-route")).isEqualTo(1);
		assertThat(service.nextVersion(7L, "orders")).isEqualTo(6);
	}

}
