package com.yawolart.gatyart_api_management_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yawolart.gatyart_api_management_service.model.AuditRecord;

public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long> {
}
