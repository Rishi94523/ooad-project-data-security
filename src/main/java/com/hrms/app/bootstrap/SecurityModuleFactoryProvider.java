package com.hrms.app.bootstrap;

import java.nio.file.Path;
import java.util.List;

public class SecurityModuleFactoryProvider {
    private final List<SecurityModuleFactory> factories;

    public SecurityModuleFactoryProvider(List<SecurityModuleFactory> factories) {
        this.factories = factories;
    }

    public static SecurityModuleFactoryProvider createDefault() {
        return new SecurityModuleFactoryProvider(List.of(
                new DbJarSecurityModuleFactory(Path.of("libs", "hrms-database-all.jar")),
                new InMemorySecurityModuleFactory()
        ));
    }

    public SecurityRuntimeModule createModule() {
        return factories.stream()
                .filter(SecurityModuleFactory::supports)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No supported security module factory found"))
                .createModule();
    }
}
