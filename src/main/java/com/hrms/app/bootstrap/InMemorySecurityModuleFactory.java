package com.hrms.app.bootstrap;

import com.hrms.integration.db.DatabaseIntegration;
import com.hrms.security.interfaces.IAuditService;
import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.interfaces.IEncryptionService;
import com.hrms.security.repository.IAuditLogRepository;
import com.hrms.security.repository.IEmployeeSecureDataRepository;
import com.hrms.security.repository.IPermissionRepository;
import com.hrms.security.repository.ISuccessionPlanRepository;
import com.hrms.security.repository.IUserCredentialRepository;
import com.hrms.security.repository.IUserRoleRepository;
import com.hrms.security.service.AuditServiceImpl;
import com.hrms.security.service.AuthenticationServiceImpl;
import com.hrms.security.service.AuthorizationServiceImpl;
import com.hrms.security.service.EncryptionServiceImpl;

public class InMemorySecurityModuleFactory implements SecurityModuleFactory {
    @Override
    public boolean supports() {
        return true;
    }

    @Override
    public SecurityRuntimeModule createModule() {
        IEncryptionService encryptionService = new EncryptionServiceImpl();
        IUserCredentialRepository credentialRepository = DemoDataFactory.createCredentialRepository();
        IUserRoleRepository userRoleRepository = DemoDataFactory.createUserRoleRepository();
        IPermissionRepository permissionRepository = DemoDataFactory.createPermissionRepository();
        IEmployeeSecureDataRepository employeeSecureDataRepository =
                DemoDataFactory.createEmployeeSecureDataRepository(encryptionService);
        ISuccessionPlanRepository successionPlanRepository =
                DemoDataFactory.createSuccessionPlanRepository(encryptionService);
        IAuditLogRepository auditLogRepository = DemoDataFactory.createAuditLogRepository();

        IAuthenticationService authenticationService =
                new AuthenticationServiceImpl(credentialRepository, userRoleRepository);
        IAuthorizationService authorizationService = new AuthorizationServiceImpl(permissionRepository);
        IAuditService auditService = new AuditServiceImpl(auditLogRepository);

        return new SecurityRuntimeModule(
                DatabaseIntegration.unavailable("In-memory demo mode"),
                authenticationService,
                authorizationService,
                encryptionService,
                auditService,
                employeeSecureDataRepository,
                successionPlanRepository,
                "In-memory demo mode"
        );
    }
}
