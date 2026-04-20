package com.hrms.security.model;

import java.util.Map;

public class SuccessionPlanRecord {
    private final String employeeId;
    private final String successorEmployeeId;
    private final String readinessLevel;
    private final Map<String, String> sensitiveFields;

    public SuccessionPlanRecord(
            String employeeId,
            String successorEmployeeId,
            String readinessLevel,
            Map<String, String> sensitiveFields) {
        this.employeeId = employeeId;
        this.successorEmployeeId = successorEmployeeId;
        this.readinessLevel = readinessLevel;
        this.sensitiveFields = sensitiveFields;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getSuccessorEmployeeId() {
        return successorEmployeeId;
    }

    public String getReadinessLevel() {
        return readinessLevel;
    }

    public Map<String, String> getSensitiveFields() {
        return sensitiveFields;
    }
}
