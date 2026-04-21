package com.hrms.app.bootstrap;

import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;
import com.hrms.security.repository.IEmployeeSecureDataRepository;
import com.hrms.security.repository.ISuccessionPlanRepository;

public class SecurityRuntimeModule {
    private final DatabaseIntegration databaseIntegration;
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final IEmployeeSecureDataRepository employeeSecureDataRepository;
    private final ISuccessionPlanRepository successionPlanRepository;
    private final String runtimeMode;

    public SecurityRuntimeModule(
            DatabaseIntegration databaseIntegration,
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            IEmployeeSecureDataRepository employeeSecureDataRepository,
            ISuccessionPlanRepository successionPlanRepository,
            String runtimeMode) {
        this.databaseIntegration = databaseIntegration;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.employeeSecureDataRepository = employeeSecureDataRepository;
        this.successionPlanRepository = successionPlanRepository;
        this.runtimeMode = runtimeMode;
    }

    public DatabaseIntegration getDatabaseIntegration() {
        return databaseIntegration;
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

    public IEmployeeSecureDataRepository getEmployeeSecureDataRepository() {
        return employeeSecureDataRepository;
    }

    public ISuccessionPlanRepository getSuccessionPlanRepository() {
        return successionPlanRepository;
    }

    public String getRuntimeMode() {
        return runtimeMode;
    }
}
