package com.hrms.security.repository.memory;

import com.hrms.security.model.EmployeeRecord;
import com.hrms.security.repository.IEmployeeSecureDataRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryEmployeeSecureDataRepository implements IEmployeeSecureDataRepository {
    private final Map<String, EmployeeRecord> employeesById = new LinkedHashMap<>();

    public InMemoryEmployeeSecureDataRepository(List<EmployeeRecord> employeeRecords) {
        for (EmployeeRecord employeeRecord : employeeRecords) {
            employeesById.put(employeeRecord.getEmployeeId(), employeeRecord);
        }
    }

    @Override
    public EmployeeRecord getEmployeeById(String employeeId) {
        return employeesById.get(employeeId);
    }

    @Override
    public void updateEmployeeSensitiveFields(String employeeId, Map<String, String> encryptedFields) {
        EmployeeRecord existingRecord = employeesById.get(employeeId);
        if (existingRecord == null) {
            return;
        }
        employeesById.put(employeeId, new EmployeeRecord(
                existingRecord.getEmployeeId(),
                existingRecord.getFullName(),
                encryptedFields
        ));
    }
}
