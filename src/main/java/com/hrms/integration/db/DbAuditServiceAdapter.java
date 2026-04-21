package com.hrms.integration.db;

import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.model.AuditEntry;

import java.time.LocalDateTime;
import java.util.List;

public class DbAuditServiceAdapter implements IAuditService {
    private final com.hrms.db.repositories.security.IAuditService delegate;

    public DbAuditServiceAdapter(com.hrms.db.repositories.security.IAuditService delegate) {
        this.delegate = delegate;
    }

    @Override
    public void logAccess(String userId, String resource, String action, String status, LocalDateTime timestamp) {
        delegate.logAccess(userId, resource, action, status, timestamp);
    }

    @Override
    public List<AuditEntry> getAuditLogs(LocalDateTime fromDate, LocalDateTime toDate, String userId) {
        return delegate.getAuditLogs(fromDate, toDate, userId).stream()
                .map(entry -> new AuditEntry(
                        entry.getUserId(),
                        entry.getResource(),
                        entry.getAction(),
                        entry.getStatus(),
                        entry.getTimestamp()
                ))
                .toList();
    }
}
