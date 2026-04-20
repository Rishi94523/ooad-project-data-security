package com.hrms.app;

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
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final IEmployeeSecureDataRepository employeeSecureDataRepository;
    private final ISuccessionPlanRepository successionPlanRepository;

    public SecurityDemoFacade(
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            IEmployeeSecureDataRepository employeeSecureDataRepository,
            ISuccessionPlanRepository successionPlanRepository) {
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.employeeSecureDataRepository = employeeSecureDataRepository;
        this.successionPlanRepository = successionPlanRepository;
    }

    public String simulateSelfServiceLogin() {
        AuthResult result = authenticationService.authenticate("employee1", "pass123");
        return "Self-Service Portal login: " + (result.isAuthenticated() ? "success" : "failed")
                + " | token=" + result.getToken();
    }

    public String simulateEmployeeDatabaseAccess() {
        AccessDecision decision = authorizationService.authorize("U-2001", "HR_MANAGER", "EMPLOYEE_PROFILE", "READ");
        if (!decision.isAllowed()) {
            auditService.logAccess("U-2001", "EMPLOYEE_PROFILE", "READ", "DENIED", LocalDateTime.now());
            return "Employee Database access denied: " + decision.getReason();
        }

        EmployeeRecord record = employeeSecureDataRepository.getEmployeeById("EMP-1001");
        String decryptedBankAccount = encryptionService.decrypt(record.getSensitiveFields().get("bankAccount"));
        auditService.logAccess("U-2001", "EMPLOYEE_PROFILE", "READ", "SUCCESS", LocalDateTime.now());
        return "Employee Database access granted for " + record.getFullName()
                + " | bankAccount=" + encryptionService.mask(decryptedBankAccount);
    }

    public String simulateSuccessionPlanningAccess() {
        AccessDecision decision = authorizationService.authorize("U-2001", "HR_MANAGER", "SUCCESSION_PLAN", "READ");
        if (!decision.isAllowed()) {
            auditService.logAccess("U-2001", "SUCCESSION_PLAN", "READ", "DENIED", LocalDateTime.now());
            return "Succession Planning access denied: " + decision.getReason();
        }

        SuccessionPlanRecord plan = successionPlanRepository.getSuccessionPlanByEmployeeId("EMP-1001");
        String notes = encryptionService.decrypt(plan.getSensitiveFields().get("developmentNotes"));
        auditService.logAccess("U-2001", "SUCCESSION_PLAN", "READ", "SUCCESS", LocalDateTime.now());
        return "Succession Planning access granted | successor=" + plan.getSuccessorEmployeeId()
                + " | readiness=" + plan.getReadinessLevel()
                + " | notes=" + encryptionService.mask(notes);
    }

    public String simulateAnalyticsDashboardAccess() {
        AccessDecision decision = authorizationService.authorize("U-3001", "HR_ANALYST", "HR_ANALYTICS_DASHBOARD", "VIEW");
        if (!decision.isAllowed()) {
            auditService.logAccess("U-3001", "HR_ANALYTICS_DASHBOARD", "VIEW", "DENIED", LocalDateTime.now());
            return "HR Analytics dashboard access denied: " + decision.getReason();
        }

        Map<String, String> analyticsPreview = new LinkedHashMap<>();
        analyticsPreview.put("headcount", "248");
        analyticsPreview.put("turnoverRate", "6.2%");
        analyticsPreview.put("highRiskSuccessors", "7");
        analyticsPreview.put("sensitiveCompBand", encryptionService.mask("Band-9 Confidential"));

        auditService.logAccess("U-3001", "HR_ANALYTICS_DASHBOARD", "VIEW", "SUCCESS", LocalDateTime.now());
        return "HR Analytics dashboard access granted | preview=" + analyticsPreview;
    }

    public List<AuditEntry> getRecentAuditEntries() {
        return auditService.getAuditLogs(LocalDateTime.now().minusDays(7), LocalDateTime.now(), null);
    }
}
