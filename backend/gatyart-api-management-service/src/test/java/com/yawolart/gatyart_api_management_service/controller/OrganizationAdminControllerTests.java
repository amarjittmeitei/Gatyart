package com.yawolart.gatyart_api_management_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.yawolart.gatyart_api_management_service.configuration.AuthConfig;
import com.yawolart.gatyart_api_management_service.configuration.SecurityConfig;
import com.yawolart.gatyart_api_management_service.dto.OrganizationAdminResponse;
import com.yawolart.gatyart_api_management_service.service.OrganizationAdminService;

/** Needs no database. */
@WebMvcTest(controllers = OrganizationAdminController.class,
		properties = "gatyart.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import({ AuthConfig.class, SecurityConfig.class })
class OrganizationAdminControllerTests {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private OrganizationAdminService organizationAdminService;

	@Test
	void platformAdminCreatesAdminWithoutPasswordInResponse() throws Exception {
		when(organizationAdminService.create(eq(1L), any()))
				.thenReturn(new OrganizationAdminResponse(5L, 1L, "acme-admin", true, Instant.EPOCH));

		mvc.perform(createAdmin("long-enough-password").with(role("PLATFORM_ADMIN")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value("acme-admin"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void othersCannotCreateAdmin() throws Exception {
		mvc.perform(createAdmin("long-enough-password").with(role("TENANT_ADMIN"))).andExpect(status().isForbidden());
		mvc.perform(createAdmin("long-enough-password")).andExpect(status().isUnauthorized());

		verifyNoInteractions(organizationAdminService);
	}

	@Test
	void rejectsShortPassword() throws Exception {
		mvc.perform(createAdmin("short").with(role("PLATFORM_ADMIN")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.password").exists());
	}

	private MockHttpServletRequestBuilder createAdmin(String password) {
		return post("/api/v1/organizations/1/admin").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\": \"acme-admin\", \"password\": \"" + password + "\"}");
	}

	private RequestPostProcessor role(String role) {
		return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
	}

}
