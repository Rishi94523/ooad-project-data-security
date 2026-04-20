package com.hrms.security.repository.memory;

import com.hrms.security.model.SuccessionPlanRecord;
import com.hrms.security.repository.ISuccessionPlanRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemorySuccessionPlanRepository implements ISuccessionPlanRepository {
    private final Map<String, SuccessionPlanRecord> plansByEmployeeId = new LinkedHashMap<>();

    public InMemorySuccessionPlanRepository(List<SuccessionPlanRecord> planRecords) {
        for (SuccessionPlanRecord planRecord : planRecords) {
            plansByEmployeeId.put(planRecord.getEmployeeId(), planRecord);
        }
    }

    @Override
    public SuccessionPlanRecord getSuccessionPlanByEmployeeId(String employeeId) {
        return plansByEmployeeId.get(employeeId);
    }

    @Override
    public void updateSuccessionSensitiveFields(String employeeId, Map<String, String> encryptedFields) {
        SuccessionPlanRecord existingRecord = plansByEmployeeId.get(employeeId);
        if (existingRecord == null) {
            return;
        }
        plansByEmployeeId.put(employeeId, new SuccessionPlanRecord(
                existingRecord.getEmployeeId(),
                existingRecord.getSuccessorEmployeeId(),
                existingRecord.getReadinessLevel(),
                encryptedFields
        ));
    }
}
