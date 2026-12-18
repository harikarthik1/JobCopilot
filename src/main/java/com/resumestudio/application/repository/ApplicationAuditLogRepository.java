package com.resumestudio.application.repository;

import com.resumestudio.application.entity.ApplicationAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationAuditLogRepository extends JpaRepository<ApplicationAuditLog, UUID> {
    List<ApplicationAuditLog> findByApplicationIdOrderByChangedAtAsc(UUID applicationId);
}
