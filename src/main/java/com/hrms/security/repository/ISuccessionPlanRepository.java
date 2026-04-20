package com.hrms.security.repository;

import com.hrms.security.model.SuccessionPlanRecord;

import java.util.Map;

public interface ISuccessionPlanRepository {
    SuccessionPlanRecord getSuccessionPlanByEmployeeId(String employeeId);

    void updateSuccessionSensitiveFields(String employeeId, Map<String, String> encryptedFields);
}
