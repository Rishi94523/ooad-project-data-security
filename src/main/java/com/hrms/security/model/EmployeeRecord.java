package com.hrms.security.model;

import java.util.Map;

public class EmployeeRecord {
    private final String employeeId;
    private final String fullName;
    private final Map<String, String> sensitiveFields;

    public EmployeeRecord(String employeeId, String fullName, Map<String, String> sensitiveFields) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.sensitiveFields = sensitiveFields;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }

    public Map<String, String> getSensitiveFields() {
        return sensitiveFields;
    }
}
