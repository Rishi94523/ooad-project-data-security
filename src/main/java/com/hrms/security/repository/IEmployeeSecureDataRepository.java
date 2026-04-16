package com.hrms.security.repository;

import com.hrms.security.model.EmployeeRecord;

import java.util.Map;

public interface IEmployeeSecureDataRepository {
    EmployeeRecord getEmployeeById(String employeeId);

    void updateEmployeeSensitiveFields(String employeeId, Map<String, String> encryptedFields);
}
