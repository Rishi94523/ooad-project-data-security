package com.hrms.app;

import com.hrms.app.bootstrap.SecurityModuleFactoryProvider;
import com.hrms.app.bootstrap.SecurityRuntimeModule;
import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;

public class SecuritySubsystemContext {
    private final DatabaseIntegration databaseIntegration;
    private final IAuthenticationService authenticationService;
    private final IAuthorizationService authorizationService;
    private final IEncryptionService encryptionService;
    private final IAuditService auditService;
    private final String runtimeMode;
    private final SecurityDemoFacade demoFacade;

    public SecuritySubsystemContext(
            DatabaseIntegration databaseIntegration,
            IAuthenticationService authenticationService,
            IAuthorizationService authorizationService,
            IEncryptionService encryptionService,
            IAuditService auditService,
            String runtimeMode,
            SecurityDemoFacade demoFacade) {
        this.databaseIntegration = databaseIntegration;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.runtimeMode = runtimeMode;
        this.demoFacade = demoFacade;
    }

    public static SecuritySubsystemContext createDefault() {
        SecurityRuntimeModule module = SecurityModuleFactoryProvider.createDefault().createModule();
        SecurityDemoFacade demoFacade = new SecurityDemoFacade(module);

        return new SecuritySubsystemContext(
                module.getDatabaseIntegration(),
                module.getAuthenticationService(),
                module.getAuthorizationService(),
                module.getEncryptionService(),
                module.getAuditService(),
                module.getRuntimeMode(),
                demoFacade
        );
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

    public String getRuntimeMode() {
        return runtimeMode;
    }

    public SecurityDemoFacade getDemoFacade() {
        return demoFacade;
    }
}
