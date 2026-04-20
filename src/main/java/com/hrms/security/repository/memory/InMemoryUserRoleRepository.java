package com.hrms.security.repository.memory;

import com.hrms.security.repository.IUserRoleRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryUserRoleRepository implements IUserRoleRepository {
    private final Map<String, List<String>> rolesByUserId = new LinkedHashMap<>();

    public InMemoryUserRoleRepository(Map<String, List<String>> rolesByUserId) {
        this.rolesByUserId.putAll(rolesByUserId);
    }

    @Override
    public List<String> getRolesByUserId(String userId) {
        return rolesByUserId.getOrDefault(userId, Collections.emptyList());
    }
}
