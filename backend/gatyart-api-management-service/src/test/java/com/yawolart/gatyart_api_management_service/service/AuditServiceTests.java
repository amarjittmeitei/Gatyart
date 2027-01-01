package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.model.AuditAction;
import com.yawolart.gatyart_api_management_service.model.AuditRecord;
import com.yawolart.gatyart_api_management_service.repository.AuditRecordRepository;

/** Needs no database. */
class AuditServiceTests {

	private final AuditRecordRepository auditRecords = mock(AuditRecordRepository.class);

	private final AuditService auditService = new AuditService(auditRecords);

	private final Jwt token = Jwt.withTokenValue("token").header("alg", "none").subject("acme-admin")
			.claim("organization_id", 7L).build();

	@Test
	void recordsSuccess() {
		String value = auditService.call(token, AuditAction.UPDATE_ROUTE, "orders", "details", () -> "done");

		assertThat(value).isEqualTo("done");
		AuditRecord saved = savedRecord();
		assertThat(saved.getOrganizationId()).isEqualTo(7L);
		assertThat(saved.getActor()).isEqualTo("acme-admin");
		assertThat(saved.getAction()).isEqualTo("UPDATE_ROUTE");
		assertThat(saved.getResourceType()).isEqualTo("API_ROUTE");
		assertThat(saved.getResourceId()).isEqualTo("orders");
		assertThat(saved.getResult()).isEqualTo("SUCCESS");
		assertThat(saved.getDetails()).isEqualTo("details");
	}

	@Test
	void recordsFailureAndStillThrows() {
		ResponseStatusException failure = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong password");

		assertThatThrownBy(() -> auditService.run(token, AuditAction.CHANGE_PASSWORD, "acme-admin", null, () -> {
			throw failure;
		})).isSameAs(failure);

		AuditRecord saved = savedRecord();
		assertThat(saved.getResult()).isEqualTo("FAILURE");
		assertThat(saved.getDetails()).isEqualTo("Wrong password");
	}

	@Test
	void hidesInternalErrorMessages() {
		assertThatThrownBy(() -> auditService.run(token, AuditAction.DELETE_ROUTE, "orders", null, () -> {
			throw new IllegalStateException("select secret from somewhere");
		})).isInstanceOf(IllegalStateException.class);

		assertThat(savedRecord().getDetails()).isEqualTo("Unexpected error: IllegalStateException");
	}

	@Test
	void changeStillSucceedsWhenAuditCannotBeSaved() {
		when(auditRecords.save(any())).thenThrow(new IllegalStateException("database down"));

		String value = auditService.call(token, AuditAction.UPDATE_ROUTE, "orders", null, () -> "done");

		assertThat(value).isEqualTo("done");
	}

	private AuditRecord savedRecord() {
		ArgumentCaptor<AuditRecord> saved = ArgumentCaptor.forClass(AuditRecord.class);
		verify(auditRecords).save(saved.capture());
		return saved.getValue();
	}

}
