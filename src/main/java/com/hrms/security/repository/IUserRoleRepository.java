package com.hrms.security.repository;

import java.util.List;

public interface IUserRoleRepository {
    List<String> getRolesByUserId(String userId);
}
