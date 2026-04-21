package com.hrms.app.bootstrap;

import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IEncryptionService;
import com.hrms.security.repository.IEmployeeSecureDataRepository;
import com.hrms.security.repository.ISuccessionPlanRepository;

import java.nio.file.Path;

public class DbJarSecurityModuleFactory implements SecurityModuleFactory {
    private final Path jarPath;
    private DatabaseIntegration cachedIntegration;

    public DbJarSecurityModuleFactory(Path jarPath) {
        this.jarPath = jarPath;
    }

    @Override
    public boolean supports() {
        cachedIntegration = DatabaseIntegration.tryCreate(jarPath);
        return cachedIntegration.isActive();
    }

    @Override
    public SecurityRuntimeModule createModule() {
        DatabaseIntegration databaseIntegration =
                cachedIntegration != null ? cachedIntegration : DatabaseIntegration.tryCreate(jarPath);
        if (!databaseIntegration.isActive()) {
            throw new IllegalStateException(databaseIntegration.getStatusMessage());
        }

        IEncryptionService encryptionService = databaseIntegration.getEncryptionService();
        IEmployeeSecureDataRepository employeeSecureDataRepository =
                DemoDataFactory.createEmployeeSecureDataRepository(encryptionService);
        ISuccessionPlanRepository successionPlanRepository =
                DemoDataFactory.createSuccessionPlanRepository(encryptionService);

        return new SecurityRuntimeModule(
                databaseIntegration,
                databaseIntegration.getAuthenticationService(),
                databaseIntegration.getAuthorizationService(),
                encryptionService,
                databaseIntegration.getAuditService(),
                employeeSecureDataRepository,
                successionPlanRepository,
                databaseIntegration.getStatusMessage()
        );
    }
}
