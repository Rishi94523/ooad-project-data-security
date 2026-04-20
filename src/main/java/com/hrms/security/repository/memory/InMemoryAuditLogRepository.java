package com.hrms.security.repository.memory;

import com.hrms.security.model.AuditEntry;
import com.hrms.security.repository.IAuditLogRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InMemoryAuditLogRepository implements IAuditLogRepository {
    private final List<AuditEntry> auditEntries = new ArrayList<>();

    public InMemoryAuditLogRepository(List<AuditEntry> initialEntries) {
        auditEntries.addAll(initialEntries);
    }

    @Override
    public void saveAuditLog(AuditEntry auditEntry) {
        auditEntries.add(auditEntry);
    }

    @Override
    public List<AuditEntry> findAuditLogs(LocalDateTime fromDate, LocalDateTime toDate, String userId) {
        return auditEntries.stream()
                .filter(entry -> fromDate == null || !entry.getTimestamp().isBefore(fromDate))
                .filter(entry -> toDate == null || !entry.getTimestamp().isAfter(toDate))
                .filter(entry -> userId == null || userId.isBlank() || userId.equals(entry.getUserId()))
                .sorted(Comparator.comparing(AuditEntry::getTimestamp).reversed())
                .toList();
    }
}
