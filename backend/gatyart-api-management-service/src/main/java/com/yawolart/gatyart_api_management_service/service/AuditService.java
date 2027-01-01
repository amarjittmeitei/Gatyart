package com.yawolart.gatyart_api_management_service.service;

import java.time.Instant;
import java.util.function.Supplier;

import org.slf4j.MDC;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.yawolart.gatyart_api_management_service.filter.CorrelationIdFilter;
import com.yawolart.gatyart_api_management_service.model.AuditAction;
import com.yawolart.gatyart_api_management_service.model.AuditRecord;
import com.yawolart.gatyart_api_management_service.repository.AuditRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Runs a change and records whether it worked. Call it from a controller, outside any transaction,
 * so that the record is kept when the change itself is rolled back. Never pass secrets as details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

	private final AuditRecordRepository auditRecords;

	public void run(
			Jwt token,
			AuditAction action,
			String resourceId,
			String details,
			Runnable change
	){
		call(token, action, resourceId, details, () -> {
			change.run();
			return null;
		});
	}

	public <T> T call(
			Jwt token,
			AuditAction action,
			String resourceId,
			String details,
			Supplier<T> change) {
		long startedAt = System.nanoTime();
		T value;
		try {
			value = change.get();
		}
		catch (RuntimeException ex) {
			save(token, action, resourceId, startedAt, "FAILURE", reason(ex));
			throw ex;
		}
		save(token, action, resourceId, startedAt, "SUCCESS", details);
		return value;
	}

	private void save(
			Jwt token,
			AuditAction action,
			String resourceId,
			long startedAt,
			String result,
			String details
	){
		try {
			auditRecords.save(AuditRecord.builder()
					.organizationId(token.getClaim("organization_id"))
					.actor(token.getSubject())
					.action(action.name())
					.resourceType(action.getResourceType())
					.resourceId(shorten(resourceId, 100))
					.correlationId(MDC.get(CorrelationIdFilter.MDC_KEY))
					.durationMs((System.nanoTime() - startedAt) / 1_000_000)
					.result(result)
					.details(shorten(details, 2000))
					.createdAt(Instant.now())
					.build());
		}
		catch (RuntimeException ex) {
			// The change is already saved or rejected, so the caller must still get that answer
			log.error("Could not save audit record: {} {} by {}", action, result, token.getSubject(), ex);
		}
	}

	/** Unexpected errors can contain SQL or other internals, so only their type is recorded. */
	private String reason(RuntimeException ex) {
		return ex instanceof ResponseStatusException expected ? expected.getReason()
				: "Unexpected error: " + ex.getClass().getSimpleName();
	}

	private String shorten(String text, int maxLength) {
		return text == null || text.length() <= maxLength ? text : text.substring(0, maxLength);
	}

}
