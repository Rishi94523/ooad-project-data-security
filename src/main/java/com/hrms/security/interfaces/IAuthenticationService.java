package com.hrms.security.interfaces;

import com.hrms.security.model.AuthResult;
import com.hrms.security.model.UserSession;

public interface IAuthenticationService {
    AuthResult authenticate(String username, String password);

    UserSession validateToken(String token);

    boolean logout(String token);
}
