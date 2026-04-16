package com.hrms.security.repository;

import com.hrms.security.model.AuditEntry;

import java.time.LocalDateTime;
import java.util.List;

public interface IAuditLogRepository {
    void saveAuditLog(AuditEntry auditEntry);

    List<AuditEntry> findAuditLogs(LocalDateTime fromDate, LocalDateTime toDate, String userId);
}
