package com.yawolart.gatyart_api_management_service.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.dto.CreateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.dto.OrganizationResponse;
import com.yawolart.gatyart_api_management_service.dto.UpdateOrganizationRequest;
import com.yawolart.gatyart_api_management_service.model.Organization;
import com.yawolart.gatyart_api_management_service.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationService {

	private final OrganizationRepository organizations;

	@Transactional
	public OrganizationResponse create(CreateOrganizationRequest request) {
		return save(new Organization(request.name(), request.slug()));
	}

	public Page<OrganizationResponse> list(Pageable pageable) {
		return organizations.findByDeletedAtIsNull(pageable).map(OrganizationResponse::from);
	}

	public OrganizationResponse get(Long id) {
		return OrganizationResponse.from(find(id));
	}

	@Transactional
	public OrganizationResponse update(Long id, UpdateOrganizationRequest request) {
		Organization organization = find(id);
		organization.update(request.name(), request.status());
		return save(organization);
	}

	@Transactional
	public void delete(Long id) {
		find(id).delete(); // saved when the transaction commits
	}

	private OrganizationResponse save(Organization organization) {
		try {
			return OrganizationResponse.from(organizations.saveAndFlush(organization));
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"This name or slug is already used by another organization, possibly a deleted one", ex);
		}
	}

	private Organization find(Long id) {
		return organizations.findByIdAndDeletedAtIsNull(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization " + id + " was not found"));
	}

}
