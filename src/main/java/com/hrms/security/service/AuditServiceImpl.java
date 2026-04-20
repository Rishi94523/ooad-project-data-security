package com.hrms.security.service;

import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.model.AuditEntry;
import com.hrms.security.repository.IAuditLogRepository;

import java.time.LocalDateTime;
import java.util.List;

public class AuditServiceImpl implements IAuditService {
    private final IAuditLogRepository auditLogRepository;

    public AuditServiceImpl(IAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void logAccess(String userId, String resource, String action, String status, LocalDateTime timestamp) {
        auditLogRepository.saveAuditLog(new AuditEntry(userId, resource, action, status, timestamp));
    }

    @Override
    public List<AuditEntry> getAuditLogs(LocalDateTime fromDate, LocalDateTime toDate, String userId) {
        return auditLogRepository.findAuditLogs(fromDate, toDate, userId);
    }
}
