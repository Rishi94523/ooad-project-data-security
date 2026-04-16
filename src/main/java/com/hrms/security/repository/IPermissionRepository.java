package com.hrms.security.repository;

import java.util.List;

public interface IPermissionRepository {
    List<String> getPermissionsByRole(String roleName);
}
