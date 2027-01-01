package com.yawolart.gatyart_api_management_service.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.configuration.AuthConfig;
import com.yawolart.gatyart_api_management_service.configuration.SecurityConfig;
import com.yawolart.gatyart_api_management_service.dto.ApiRouteResponse;
import com.yawolart.gatyart_api_management_service.model.AuditRecord;
import com.yawolart.gatyart_api_management_service.repository.AuditRecordRepository;
import com.yawolart.gatyart_api_management_service.service.ApiRouteService;
import com.yawolart.gatyart_api_management_service.service.AuditService;
import com.yawolart.gatyart_api_management_service.service.TenantAccountService;

/** Needs no database. */
@WebMvcTest(controllers = ApiRouteController.class,
		properties = "gatyart.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import({ AuthConfig.class, SecurityConfig.class, AuditService.class })
class ApiRouteControllerTests {

	private static final String PATH = "/api/v1/me/routes";

	private static final String ROUTE_JSON = """
			{"routeId": "orders", "name": "Orders", "pathPattern": "/orders/**",
			 "targetBaseUrl": "http://orders:8080", "allowedMethods": ["GET"],
			 "responseTimeoutMs": 3000, "idempotencyEnabled": false, "active": true}""";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AuditRecordRepository auditRecords;

	@MockitoBean
	private ApiRouteService apiRouteService;

	@MockitoBean
	private TenantAccountService tenantAccountService;

	@Test
	void createsInOrganizationFromToken() throws Exception {
		when(apiRouteService.create(eq(7L), any())).thenReturn(new ApiRouteResponse("orders", "Orders", "/orders/**",
				"http://orders:8080", "", List.of("GET"), null, 3000, false, true, List.of(), 1, Instant.EPOCH, Instant.EPOCH));

		mvc.perform(post(PATH).with(user("TENANT_ADMIN")).header("X-Correlation-Id", "request-1")
				.contentType(MediaType.APPLICATION_JSON).content(ROUTE_JSON))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", PATH + "/orders"))
				.andExpect(header().string("X-Correlation-Id", "request-1"));

		ArgumentCaptor<AuditRecord> saved = ArgumentCaptor.forClass(AuditRecord.class);
		verify(auditRecords).save(saved.capture());
		assertThat(saved.getValue().getAction()).isEqualTo("CREATE_ROUTE");
		assertThat(saved.getValue().getCorrelationId()).isEqualTo("request-1");
	}

	@Test
	void onlyTenantAdminsMayCall() throws Exception {
		mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
		mvc.perform(get(PATH).with(user("PLATFORM_ADMIN"))).andExpect(status().isForbidden());

		verifyNoInteractions(apiRouteService);
	}

	@Test
	void blockedAccountIsRejected() throws Exception {
		doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED)).when(tenantAccountService)
				.requireActive(7L, "acme-admin");

		mvc.perform(get(PATH).with(user("TENANT_ADMIN"))).andExpect(status().isUnauthorized());

		verifyNoInteractions(apiRouteService);
	}

	@Test
	void reportsInvalidFields() throws Exception {
		String invalid = ROUTE_JSON.replace("http://orders:8080", "ftp://orders").replace("3000", "0");

		mvc.perform(post(PATH).with(user("TENANT_ADMIN")).contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.targetBaseUrl").exists())
				.andExpect(jsonPath("$.errors.responseTimeoutMs").exists());
	}

	@Test
	void rejectsUnsafeHeaderRules() throws Exception {
		String hostRule = ROUTE_JSON.replace("\"active\": true", """
				"active": true, "headerRules": [
				{"direction": "REQUEST", "action": "SET", "name": "Host", "value": "internal"}]""");
		String lineBreak = ROUTE_JSON.replace("\"active\": true", """
				"active": true, "headerRules": [
				{"direction": "REQUEST", "action": "SET", "name": "X-Tenant", "value": "a\\r\\nX-Admin: true"}]""");

		mvc.perform(post(PATH).with(user("TENANT_ADMIN")).contentType(MediaType.APPLICATION_JSON).content(hostRule))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.headerRules").exists());
		mvc.perform(post(PATH).with(user("TENANT_ADMIN")).contentType(MediaType.APPLICATION_JSON).content(lineBreak))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors['headerRules[0].value']").exists());

		verifyNoInteractions(apiRouteService);
	}

	private RequestPostProcessor user(String role) {
		return jwt().jwt(token -> token.subject("acme-admin").claim("organization_id", 7L))
				.authorities(new SimpleGrantedAuthority("ROLE_" + role));
	}

}
