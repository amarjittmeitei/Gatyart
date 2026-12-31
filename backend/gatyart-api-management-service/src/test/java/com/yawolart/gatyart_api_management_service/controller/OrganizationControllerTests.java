package com.yawolart.gatyart_api_management_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.yawolart.gatyart_api_management_service.configuration.AuthConfig;
import com.yawolart.gatyart_api_management_service.configuration.SecurityConfig;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.model.OrganizationStatus;
import com.yawolart.gatyart_api_management_service.service.OrganizationService;

/** Uses real signed tokens, like the ones login returns. Needs no database. */
@WebMvcTest(controllers = OrganizationController.class,
		properties = "gatyart.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import({ AuthConfig.class, SecurityConfig.class })
class OrganizationControllerTests {

	private static final String PATH = "/api/v1/organizations";

	private static final String CREATE_JSON = """
			{"name": "Acme", "slug": "acme"}""";

	private static final String UPDATE_JSON = """
			{"name": "Acme", "status": "SUSPENDED"}""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JwtEncoder jwtEncoder;

	@MockitoBean
	private OrganizationService organizationService;

	@Test
	void platformAdminCreates() throws Exception {
		when(organizationService.create(any())).thenReturn(
				new OrganizationResponse(1L, "Acme", "acme", OrganizationStatus.ACTIVE, Instant.EPOCH, Instant.EPOCH));

		mvc.perform(as("PLATFORM_ADMIN", json(post(PATH), CREATE_JSON)))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", PATH + "/1"))
				.andExpect(jsonPath("$.slug").value("acme"));
	}

	@Test
	void platformAdminDeletes() throws Exception {
		mvc.perform(as("PLATFORM_ADMIN", delete(PATH + "/1"))).andExpect(status().isNoContent());

		verify(organizationService).delete(1L);
	}

	@ParameterizedTest
	@ValueSource(strings = { "TENANT_ADMIN", "GATEWAY_SERVICE" })
	void otherRolesAreForbidden(String role) throws Exception {
		for (MockHttpServletRequestBuilder request : everyEndpoint()) {
			mvc.perform(as(role, request)).andExpect(status().isForbidden());
		}
		verifyNoInteractions(organizationService);
	}

	@Test
	void callsWithoutTokenAreUnauthorized() throws Exception {
		for (MockHttpServletRequestBuilder request : everyEndpoint()) {
			mvc.perform(request).andExpect(status().isUnauthorized());
		}
		verifyNoInteractions(organizationService);
	}

	@Test
	void expiredTokenIsUnauthorized() throws Exception {
		String expired = token("PLATFORM_ADMIN", Instant.now().minusSeconds(3600));

		mvc.perform(get(PATH).header("Authorization", "Bearer " + expired)).andExpect(status().isUnauthorized());
	}

	@Test
	void reportsInvalidFields() throws Exception {
		mvc.perform(as("PLATFORM_ADMIN", json(post(PATH), """
				{"name": "", "slug": "Not Valid"}""")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.slug").exists());
	}

	private List<MockHttpServletRequestBuilder> everyEndpoint() {
		return List.of(json(post(PATH), CREATE_JSON), get(PATH), get(PATH + "/1"),
				json(put(PATH + "/1"), UPDATE_JSON), delete(PATH + "/1"));
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private MockHttpServletRequestBuilder as(String role, MockHttpServletRequestBuilder request) {
		return request.header("Authorization", "Bearer " + token(role, Instant.now().plusSeconds(60)));
	}

	private String token(String role, Instant expiresAt) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(AuthConfig.TOKEN_ISSUER)
				.subject("someone")
				.issuedAt(expiresAt.minusSeconds(60))
				.expiresAt(expiresAt)
				.claim("role", role)
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
