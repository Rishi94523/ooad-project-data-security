package com.hrms.app;

import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;
import com.hrms.security.model.AccessDecision;
import com.hrms.security.model.AuditEntry;
import com.hrms.security.model.AuthResult;
import com.hrms.security.model.EmployeeRecord;
import com.hrms.security.model.SuccessionPlanRecord;
import com.hrms.security.repository.IEmployeeSecureDataRepository;
import com.hrms.security.repository.ISuccessionPlanRepository;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SecurityDemoFacade {
    private final DatabaseIntegration databaseIntegration;
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final IEmployeeSecureDataRepository employeeSecureDataRepository;
    private final ISuccessionPlanRepository successionPlanRepository;

    public SecurityDemoFacade(
            DatabaseIntegration databaseIntegration,
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            IEmployeeSecureDataRepository employeeSecureDataRepository,
            ISuccessionPlanRepository successionPlanRepository) {
        this.databaseIntegration = databaseIntegration;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.employeeSecureDataRepository = employeeSecureDataRepository;
        this.successionPlanRepository = successionPlanRepository;
    }

    public String simulateSelfServiceLogin() {
        String username = databaseIntegration.isActive() ? "smoke.emp001@example.com" : "employee1";
        String password = databaseIntegration.isActive() ? "SMOKE_TOKEN_001" : "pass123";
        AuthResult result = authenticationService.authenticate(username, password);
        return "Self-Service Portal login: " + (result.isAuthenticated() ? "success" : "failed")
                + " | source=" + (databaseIntegration.isActive() ? "DB_JAR" : "IN_MEMORY")
                + " | token=" + result.getToken();
    }

    public String simulateEmployeeDatabaseAccess() {
        String userId = databaseIntegration.isActive() ? "SMOKE_EMP_001" : "U-2001";
        String role = databaseIntegration.isActive() ? "ADMIN" : "HR_MANAGER";
        AccessDecision decision = authorizationService.authorize(userId, role, "EMPLOYEE_PROFILE", "READ");
        if (!decision.isAllowed()) {
            auditService.logAccess(userId, "EMPLOYEE_PROFILE", "READ", "DENIED", LocalDateTime.now());
            return "Employee Database access denied: " + decision.getReason();
        }

        if (databaseIntegration.isActive()) {
            com.hrms.db.entities.Employee employee =
                    databaseIntegration.getEmployeeService().getEmployeeById("SMOKE_EMP_001");
            auditService.logAccess(userId, "EMPLOYEE_PROFILE", "READ", "SUCCESS", LocalDateTime.now());
            if (employee == null) {
                return "Employee Database access granted | source=DB_JAR | no employee record returned";
            }
            return "Employee Database access granted | source=DB_JAR | employee="
                    + employee.getName() + " | email=" + employee.getEmail()
                    + " | nationalId=" + encryptionService.mask(employee.getNationalIdNumber());
        }

        EmployeeRecord record = employeeSecureDataRepository.getEmployeeById("EMP-1001");
        String decryptedBankAccount = encryptionService.decrypt(record.getSensitiveFields().get("bankAccount"));
        auditService.logAccess(userId, "EMPLOYEE_PROFILE", "READ", "SUCCESS", LocalDateTime.now());
        return "Employee Database access granted for " + record.getFullName()
                + " | source=IN_MEMORY | bankAccount=" + encryptionService.mask(decryptedBankAccount);
    }

    public String simulateSuccessionPlanningAccess() {
        String userId = databaseIntegration.isActive() ? "SMOKE_EMP_001" : "U-2001";
        String role = databaseIntegration.isActive() ? "ADMIN" : "HR_MANAGER";
        AccessDecision decision = authorizationService.authorize(userId, role, "SUCCESSION_PLAN", "READ");
        if (!decision.isAllowed()) {
            auditService.logAccess(userId, "SUCCESSION_PLAN", "READ", "DENIED", LocalDateTime.now());
            return "Succession Planning access denied: " + decision.getReason();
        }

        if (databaseIntegration.isActive()) {
            var poolEntry = databaseIntegration.getSuccessionPoolRepository().findByEmployeeId("SMOKE_EMP_001");
            auditService.logAccess(userId, "SUCCESSION_PLAN", "READ", "SUCCESS", LocalDateTime.now());
            if (poolEntry.isPresent()) {
                return "Succession Planning access granted | source=DB_JAR | employee="
                        + poolEntry.get().getEmpId()
                        + " | eligible=" + poolEntry.get().getEligible()
                        + " | notes=" + encryptionService.mask(poolEntry.get().getNotes());
            }
            return "Succession Planning access granted | source=DB_JAR | no succession pool entry found yet";
        }

        SuccessionPlanRecord plan = successionPlanRepository.getSuccessionPlanByEmployeeId("EMP-1001");
        String notes = encryptionService.decrypt(plan.getSensitiveFields().get("developmentNotes"));
        auditService.logAccess(userId, "SUCCESSION_PLAN", "READ", "SUCCESS", LocalDateTime.now());
        return "Succession Planning access granted | successor=" + plan.getSuccessorEmployeeId()
                + " | readiness=" + plan.getReadinessLevel()
                + " | source=IN_MEMORY | notes=" + encryptionService.mask(notes);
    }

    public String simulateAnalyticsDashboardAccess() {
        String userId = databaseIntegration.isActive() ? "SMOKE_EMP_001" : "U-3001";
        String role = databaseIntegration.isActive() ? "ADMIN" : "HR_ANALYST";
        AccessDecision decision = authorizationService.authorize(userId, role, "HR_ANALYTICS_DASHBOARD", "VIEW");
        if (!decision.isAllowed()) {
            auditService.logAccess(userId, "HR_ANALYTICS_DASHBOARD", "VIEW", "DENIED", LocalDateTime.now());
            return "HR Analytics dashboard access denied: " + decision.getReason();
        }

        Map<String, String> analyticsPreview = new LinkedHashMap<>();
        if (databaseIntegration.isActive()) {
            analyticsPreview.put("source", "DB_JAR");
            analyticsPreview.put("headcount", String.valueOf(databaseIntegration.getEmployeeService().getAllEmployees().size()));
            analyticsPreview.put("activeEmployees", String.valueOf(databaseIntegration.getEmployeeService().getActiveEmployees().size()));
            analyticsPreview.put("successionPoolSize", String.valueOf(databaseIntegration.getSuccessionPoolRepository().findAll().size()));
            analyticsPreview.put("sensitiveCompBand", encryptionService.mask("Band-9 Confidential"));
        } else {
            analyticsPreview.put("source", "IN_MEMORY");
            analyticsPreview.put("headcount", "248");
            analyticsPreview.put("turnoverRate", "6.2%");
            analyticsPreview.put("highRiskSuccessors", "7");
            analyticsPreview.put("sensitiveCompBand", encryptionService.mask("Band-9 Confidential"));
        }

        auditService.logAccess(userId, "HR_ANALYTICS_DASHBOARD", "VIEW", "SUCCESS", LocalDateTime.now());
        return "HR Analytics dashboard access granted | preview=" + analyticsPreview;
    }

    public List<AuditEntry> getRecentAuditEntries() {
        return auditService.getAuditLogs(LocalDateTime.now().minusDays(7), LocalDateTime.now(), null);
    }
}
