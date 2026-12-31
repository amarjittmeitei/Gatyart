package com.yawolart.gatyart_api_management_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;

/** Needs no database. */
class OrganizationServiceTests {

	private final OrganizationRepository organizations = mock(OrganizationRepository.class);

	private final OrganizationService organizationService = new OrganizationService(organizations);

	@Test
	void deleteKeepsTheRowAndMarksIt() {
		Organization acme = new Organization("Acme", "acme");
		when(organizations.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(acme));

		organizationService.delete(1L);

		assertThat(acme.getDeletedAt()).isNotNull();
	}

	@Test
	void duplicateIsConflict() {
		when(organizations.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

		assertThatExceptionOfType(ResponseStatusException.class)
				.isThrownBy(() -> organizationService.create(new CreateOrganizationRequest("Acme", "acme")))
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
	}

	@Test
	void missingOrDeletedIsNotFound() {
		when(organizations.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

		assertThatExceptionOfType(ResponseStatusException.class)
				.isThrownBy(() -> organizationService.get(1L))
				.satisfies(ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
	}

}
