package com.hrms.app.bootstrap;

public interface SecurityModuleFactory {
    boolean supports();

    SecurityRuntimeModule createModule();
}
