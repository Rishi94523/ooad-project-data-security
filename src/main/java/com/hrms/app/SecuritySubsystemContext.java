package com.hrms.app;

import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;
import com.hrms.security.model.AuditEntry;
import com.hrms.security.model.EmployeeRecord;
import com.hrms.security.model.SuccessionPlanRecord;
import com.hrms.security.model.UserCredential;
import com.hrms.security.repository.IAuditLogRepository;
import com.hrms.security.repository.IEmployeeSecureDataRepository;
import com.hrms.security.repository.IPermissionRepository;
import com.hrms.security.repository.ISuccessionPlanRepository;
import com.hrms.security.repository.IUserCredentialRepository;
import com.hrms.security.repository.IUserRoleRepository;
import com.hrms.security.repository.memory.InMemoryAuditLogRepository;
import com.hrms.security.repository.memory.InMemoryEmployeeSecureDataRepository;
import com.hrms.security.repository.memory.InMemoryPermissionRepository;
import com.hrms.security.repository.memory.InMemorySuccessionPlanRepository;
import com.hrms.security.repository.memory.InMemoryUserCredentialRepository;
import com.hrms.security.repository.memory.InMemoryUserRoleRepository;
import com.hrms.security.service.AuditServiceImpl;
import com.hrms.security.service.AuthenticationServiceImpl;
import com.hrms.security.service.AuthorizationServiceImpl;
import com.hrms.security.service.EncryptionServiceImpl;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SecuritySubsystemContext {
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final String runtimeMode;
    private final SecurityDemoFacade demoFacade;

    public SecuritySubsystemContext(
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            String runtimeMode,
            SecurityDemoFacade demoFacade) {
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.runtimeMode = runtimeMode;
        this.demoFacade = demoFacade;
    }

    public static SecuritySubsystemContext createDefault() {
        DatabaseIntegration databaseIntegration =
                DatabaseIntegration.tryCreate(Path.of("libs", "hrms-database-all.jar"));

        IEncryptionService encryptionService = databaseIntegration.isActive()
                ? databaseIntegration.getEncryptionService()
                : new EncryptionServiceImpl();

        IUserCredentialRepository credentialRepository = new InMemoryUserCredentialRepository(List.of(
                new UserCredential("U-1001", "employee1", AuthenticationServiceImpl.hashPassword("pass123"), "ACTIVE"),
                new UserCredential("U-2001", "hrmanager", AuthenticationServiceImpl.hashPassword("hr123"), "ACTIVE"),
                new UserCredential("U-3001", "analyst1", AuthenticationServiceImpl.hashPassword("analytics123"), "ACTIVE")
        ));

        IUserRoleRepository userRoleRepository = new InMemoryUserRoleRepository(Map.of(
                "U-1001", List.of("EMPLOYEE"),
                "U-2001", List.of("HR_MANAGER"),
                "U-3001", List.of("HR_ANALYST")
        ));

        IPermissionRepository permissionRepository = new InMemoryPermissionRepository(Map.of(
                "EMPLOYEE", List.of(
                        "SELF_SERVICE_PROFILE:READ",
                        "SELF_SERVICE_PROFILE:UPDATE"
                ),
                "HR_MANAGER", List.of(
                        "EMPLOYEE_PROFILE:READ",
                        "EMPLOYEE_PROFILE:UPDATE",
                        "SUCCESSION_PLAN:READ",
                        "SUCCESSION_PLAN:UPDATE",
                        "HR_ANALYTICS_DASHBOARD:VIEW",
                        "HR_ANALYTICS_REPORT:EXPORT"
                ),
                "HR_ANALYST", List.of(
                        "HR_ANALYTICS_DASHBOARD:VIEW",
                        "HR_ANALYTICS_REPORT:EXPORT"
                )
        ));

        Map<String, String> employeeSensitiveFields = new LinkedHashMap<>();
        employeeSensitiveFields.put("bankAccount", encryptionService.encrypt("5544332211"));
        employeeSensitiveFields.put("nationalId", encryptionService.encrypt("IND-556677"));
        employeeSensitiveFields.put("medicalNotes", encryptionService.encrypt("Diabetes review due"));

        IEmployeeSecureDataRepository employeeSecureDataRepository =
                new InMemoryEmployeeSecureDataRepository(List.of(
                        new EmployeeRecord("EMP-1001", "Aarav Menon", employeeSensitiveFields)
                ));

        Map<String, String> successionSensitiveFields = new LinkedHashMap<>();
        successionSensitiveFields.put("developmentNotes", encryptionService.encrypt("Needs leadership mentoring for 6 months"));
        successionSensitiveFields.put("hrComments", encryptionService.encrypt("Strong candidate for team lead pipeline"));

        ISuccessionPlanRepository successionPlanRepository = new InMemorySuccessionPlanRepository(List.of(
                new SuccessionPlanRecord("EMP-1001", "EMP-1042", "READY_IN_6_MONTHS", successionSensitiveFields)
        ));

        IAuditLogRepository auditLogRepository = new InMemoryAuditLogRepository(List.of(
                new AuditEntry("U-2001", "SECURITY_SYSTEM", "INITIALIZE", "SUCCESS", LocalDateTime.now().minusMinutes(15))
        ));

        IAuthenticationService authenticationService = databaseIntegration.isActive()
                ? databaseIntegration.getAuthenticationService()
                : new AuthenticationServiceImpl(credentialRepository, userRoleRepository);
        IAuthorizationService authorizationService = databaseIntegration.isActive()
                ? databaseIntegration.getAuthorizationService()
                : new AuthorizationServiceImpl(permissionRepository);
        IAuditService auditService = databaseIntegration.isActive()
                ? databaseIntegration.getAuditService()
                : new AuditServiceImpl(auditLogRepository);

        SecurityDemoFacade demoFacade = new SecurityDemoFacade(
                databaseIntegration,
                authenticationService,
                authorizationService,
                encryptionService,
                auditService,
                employeeSecureDataRepository,
                successionPlanRepository
        );

        return new SecuritySubsystemContext(
                authenticationService,
                authorizationService,
                encryptionService,
                auditService,
                databaseIntegration.getStatusMessage(),
                demoFacade
        );
    }

    public IAuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public IAuthorizationService getAuthorizationService() {
        return authorizationService;
    }

    public IEncryptionService getEncryptionService() {
        return encryptionService;
    }

    public IAuditService getAuditService() {
        return auditService;
    }

    public String getRuntimeMode() {
        return runtimeMode;
    }

    public SecurityDemoFacade getDemoFacade() {
        return demoFacade;
    }
}
