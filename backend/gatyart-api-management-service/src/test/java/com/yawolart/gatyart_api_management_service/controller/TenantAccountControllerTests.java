package com.yawolart.gatyart_api_management_service.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.yawolart.gatyart_api_management_service.dto.ChangePasswordRequest;
import com.yawolart.gatyart_api_management_service.dto.RenameOrganizationRequest;
import com.yawolart.gatyart_api_management_service.repository.AuditRecordRepository;
import com.yawolart.gatyart_api_management_service.service.AuditService;
import com.yawolart.gatyart_api_management_service.service.TenantAccountService;

/** Needs no database. */
@WebMvcTest(controllers = TenantAccountController.class,
		properties = "gatyart.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Import({ AuthConfig.class, SecurityConfig.class, AuditService.class })
class TenantAccountControllerTests {

	private static final String PASSWORD_JSON = """
			{"oldPassword": "the-old-password", "newPassword": "the-new-password"}""";

	/** Tries to change the slug and pick another organization; both must be ignored. */
	private static final String RENAME_JSON = """
			{"name": "Acme India", "slug": "hacked", "organizationId": 99}""";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AuditRecordRepository auditRecords;

	@MockitoBean
	private TenantAccountService tenantAccountService;

	@Test
	void usesOrganizationAndUsernameFromToken() throws Exception {
		mvc.perform(json("/password", PASSWORD_JSON).with(user("TENANT_ADMIN"))).andExpect(status().isNoContent());
		mvc.perform(json("/organization", RENAME_JSON).with(user("TENANT_ADMIN"))).andExpect(status().isOk());

		verify(tenantAccountService).changePassword(7L, "acme-admin",
				new ChangePasswordRequest("the-old-password", "the-new-password"));
		verify(tenantAccountService).renameOrganization(7L, "acme-admin",
				new RenameOrganizationRequest("Acme India"));
	}

	@Test
	void onlyTenantAdminsMayCall() throws Exception {
		mvc.perform(json("/password", PASSWORD_JSON)).andExpect(status().isUnauthorized());
		mvc.perform(json("/password", PASSWORD_JSON).with(user("PLATFORM_ADMIN"))).andExpect(status().isForbidden());
		mvc.perform(json("/organization", RENAME_JSON).with(user("GATEWAY_SERVICE"))).andExpect(status().isForbidden());

		verifyNoInteractions(tenantAccountService);
	}

	private MockHttpServletRequestBuilder json(String path, String body) {
		return put("/api/v1/me" + path).contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private RequestPostProcessor user(String role) {
		return jwt().jwt(token -> token.subject("acme-admin").claim("organization_id", 7L))
				.authorities(new SimpleGrantedAuthority("ROLE_" + role));
	}

}
