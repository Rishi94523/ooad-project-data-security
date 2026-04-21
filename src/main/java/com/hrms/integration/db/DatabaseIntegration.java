package com.hrms.integration.db;

import com.hrms.db.facade.HRMSDatabaseFacade;
import com.hrms.db.factory.RepositoryFactory;
import com.hrms.db.repositories.hranalytics.EmployeeService;
import com.hrms.db.repositories.succession.ISuccessionPoolRepository;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;

import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseIntegration {
    private final boolean active;
    private final String statusMessage;
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final EmployeeService employeeService;
    private final ISuccessionPoolRepository successionPoolRepository;

    private DatabaseIntegration(
            boolean active,
            String statusMessage,
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            EmployeeService employeeService,
            ISuccessionPoolRepository successionPoolRepository) {
        this.active = active;
        this.statusMessage = statusMessage;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.employeeService = employeeService;
        this.successionPoolRepository = successionPoolRepository;
    }

    public static DatabaseIntegration tryCreate(Path jarPath) {
        if (jarPath == null || !Files.exists(jarPath)) {
            return unavailable("DB JAR not found. Running in in-memory demo mode.");
        }

        try {
            HRMSDatabaseFacade facade = HRMSDatabaseFacade.getInstance();
            facade.initialize();
            Runtime.getRuntime().addShutdownHook(new Thread(facade::shutdown));

            RepositoryFactory repositories = facade.getRepositories();
            return new DatabaseIntegration(
                    true,
                    "DB integration active via " + jarPath.getFileName(),
                    new DbAuthenticationServiceAdapter(repositories.getAuthenticationService()),
                    new DbAuthorizationServiceAdapter(repositories.getAuthorizationService()),
                    new DbEncryptionServiceAdapter(repositories.getEncryptionService()),
                    new DbAuditServiceAdapter(repositories.getAuditService()),
                    repositories.getHrAnalyticsEmployeeService(),
                    repositories.getSuccessionPoolRepository()
            );
        } catch (Exception exception) {
            return unavailable("DB integration unavailable: " + exception.getMessage());
        }
    }

    private static DatabaseIntegration unavailable(String statusMessage) {
        return new DatabaseIntegration(false, statusMessage, null, null, null, null, null, null);
    }

    public boolean isActive() {
        return active;
    }

    public String getStatusMessage() {
        return statusMessage;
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

    public EmployeeService getEmployeeService() {
        return employeeService;
    }

    public ISuccessionPoolRepository getSuccessionPoolRepository() {
        return successionPoolRepository;
    }
}
