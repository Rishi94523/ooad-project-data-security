package com.hrms.security.repository.memory;

import com.hrms.security.repository.IPermissionRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryPermissionRepository implements IPermissionRepository {
    private final Map<String, List<String>> permissionsByRole = new LinkedHashMap<>();

    public InMemoryPermissionRepository(Map<String, List<String>> permissionsByRole) {
        this.permissionsByRole.putAll(permissionsByRole);
    }

    @Override
    public List<String> getPermissionsByRole(String roleName) {
        return permissionsByRole.getOrDefault(roleName, Collections.emptyList());
    }
}
