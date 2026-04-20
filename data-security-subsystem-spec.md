# Data Security Subsystem (Minimal OOAD Scope)

## 1. Best 2 subsystem integrations

For a **minimal but strong** implementation, integrate the Data Security subsystem with:

1. **Employee Database Management**
2. **Employee Self-Service Portal**

### Why these 2?

**Employee Database Management**
- This is the core source of sensitive employee data.
- Security naturally belongs here: access control, encryption, audit trail.
- It gives the DB team clear tables and repositories to build around.

**Employee Self-Service Portal**
- This is the main entry point for employees and HR staff.
- It needs login, role-based access, session/token validation, and activity logging.
- It demonstrates real subsystem interaction without adding payroll or recruitment complexity.

### Why not Payroll / Benefits / Recruitment for now?
- They are security-sensitive too, but they increase scope fast.
- Payroll especially adds tax, salary, approval, and finance logic.
- For an OOAD project, `Database + Self-Service Portal` is enough to show meaningful integration.

### Can it also integrate with Succession Planning?
- Yes, and it is actually a good third integration once the base security contracts exist.
- Succession Planning handles sensitive leadership and performance-related data, so it should reuse security instead of creating its own rules.
- The simplest approach is to let Succession Planning call the existing authorization, encryption, and audit services.

### Can it also integrate with HR Analytics & Reporting?
- Yes, and this should be treated as a reporting-side consumer of security.
- HR Analytics should not bypass security just because it works with charts or aggregated reports.
- The simplest approach is to let HR Analytics call authorization before dashboard/report access, mask sensitive values before display/export, and write audit logs for reporting actions.

---

## 2. What we should actually implement

Keep the subsystem small. Implement only these 4 capabilities:

1. **Authentication**
   - Verify username/password
   - Create session or auth token

2. **Authorization**
   - Check whether a role can access a resource/action
   - Example: employee can view own profile, HR can view all profiles

3. **Encryption**
   - Encrypt/decrypt sensitive employee fields at rest
   - Example: national ID, bank account, medical notes

4. **Audit Logging**
   - Record who accessed or modified sensitive data
   - Example: user, action, resource, timestamp, result

### Do not implement now
- Intrusion detection
- Backup and recovery workflows
- Compliance automation dashboards
- Security analytics beyond simple audit reports

Those can stay in the component diagram as future extensions, but they should not be part of your coded MVP.

---

## 3. Minimal subsystem components

### Internal components

1. **Authentication Manager**
   - Handles login and token/session creation

2. **Authorization Manager**
   - Checks permissions based on role

3. **Encryption Engine**
   - Encrypts and decrypts sensitive fields

4. **Audit Log Manager**
   - Stores access and change events

### Simple dependency flow

`Self-Service Portal / Employee DB -> Authentication -> Authorization -> Employee Data Access -> Audit Log`

If sensitive fields are involved:

`Employee DB <-> Encryption Engine`

---

## 4. Interfaces to give other subsystem teams

These are the **service interfaces** exposed by the Data Security subsystem.

### A. Authentication Interface

```text
interface IAuthenticationService
  authenticate(username, password) -> AuthResult
  validateToken(token) -> UserSession
  logout(token) -> boolean
```

**Used by**
- Employee Self-Service Portal

### B. Authorization Interface

```text
interface IAuthorizationService
  authorize(userId, role, resource, action) -> AccessDecision
```

**Used by**
- Employee Self-Service Portal
- Employee Database Management

### C. Encryption Interface

```text
interface IEncryptionService
  encrypt(plainText) -> cipherText
  decrypt(cipherText) -> plainText
  mask(plainText) -> maskedValue
```

**Used by**
- Employee Database Management

### D. Audit Logging Interface

```text
interface IAuditService
  logAccess(userId, resource, action, status, timestamp) -> void
  getAuditLogs(fromDate, toDate, userId) -> AuditLogList
```

**Used by**
- Employee Self-Service Portal
- Employee Database Management
- Succession Planning

### E. Succession Planning integration approach

Do **not** create a large new security API just for Succession Planning.

Let the Succession Planning subsystem reuse:

1. `IAuthorizationService`
2. `IEncryptionService`
3. `IAuditService`

Use them like this:
- Check whether HR/admin users can view or update succession records
- Encrypt confidential notes about successor readiness or development plans
- Log every read/update action on succession records

### F. HR Analytics & Reporting integration approach

Do **not** add a separate analytics security subsystem.

Let the HR Analytics subsystem reuse:

1. `IAuthorizationService`
2. `IEncryptionService`
3. `IAuditService`

Use them like this:
- Check whether HR analysts or HR managers can view analytics dashboards
- Mask confidential values before rendering charts, tables, or export files
- Log dashboard views and report exports for traceability

---

## 5. Interfaces to give the DB team

These are the **persistence/repository interfaces** the DB team can implement.

### A. User Credential Repository

```text
interface IUserCredentialRepository
  findByUsername(username) -> UserCredential
  updateLastLogin(userId, timestamp) -> void
```

### B. User Role Repository

```text
interface IUserRoleRepository
  getRolesByUserId(userId) -> RoleList
```

### C. Permission Repository

```text
interface IPermissionRepository
  getPermissionsByRole(roleName) -> PermissionList
```

### D. Employee Secure Data Repository

```text
interface IEmployeeSecureDataRepository
  getEmployeeById(employeeId) -> EmployeeRecord
  updateEmployeeSensitiveFields(employeeId, encryptedFields) -> void
```

### E. Audit Log Repository

```text
interface IAuditLogRepository
  saveAuditLog(auditEntry) -> void
  findAuditLogs(filters) -> AuditLogList
```

### F. Succession Plan Repository

```text
interface ISuccessionPlanRepository
  getSuccessionPlanByEmployeeId(employeeId) -> SuccessionPlanRecord
  updateSuccessionSensitiveFields(employeeId, encryptedFields) -> void
```

---

## 6. Suggested minimum database tables

The DB team only needs a few tables for this subsystem:

1. **users**
   - user_id
   - username
   - password_hash
   - employee_id
   - status
   - last_login

2. **roles**
   - role_id
   - role_name

3. **user_roles**
   - user_id
   - role_id

4. **permissions**
   - permission_id
   - role_id
   - resource
   - action

5. **employee_sensitive_data**
   - employee_id
   - encrypted_bank_account
   - encrypted_national_id
   - encrypted_medical_notes

6. **audit_logs**
   - log_id
   - user_id
   - resource
   - action
   - status
   - timestamp

7. **succession_plans**
   - employee_id
   - successor_employee_id
   - readiness_level
   - encrypted_development_notes
   - encrypted_hr_comments

---

## 7. Recommended use cases

To keep the subsystem believable but manageable, implement only these use cases:

1. **User login**
2. **View employee profile with authorization check**
3. **Update personal details with audit logging**
4. **Read/write encrypted sensitive employee data**
5. **Generate simple audit log report**

---

## 8. Integration mapping

### With Employee Self-Service Portal
- Calls `IAuthenticationService.authenticate()`
- Calls `IAuthenticationService.validateToken()`
- Calls `IAuthorizationService.authorize()`
- Calls `IAuditService.logAccess()`

### With Employee Database Management
- Calls `IAuthorizationService.authorize()`
- Calls `IEncryptionService.encrypt()/decrypt()`
- Calls `IAuditService.logAccess()`

### With Succession Planning
- Calls `IAuthorizationService.authorize()`
- Calls `IEncryptionService.encrypt()/decrypt()`
- Calls `IAuditService.logAccess()`
- Uses `ISuccessionPlanRepository` for protected succession records

### With HR Analytics & Reporting
- Calls `IAuthorizationService.authorize()`
- Calls `IEncryptionService.mask()`
- Calls `IAuditService.logAccess()`

---

## 9. Final recommendation

If you need to submit interfaces quickly, give your team these **four main subsystem interfaces**:

1. `IAuthenticationService`
2. `IAuthorizationService`
3. `IEncryptionService`
4. `IAuditService`

And give the DB team these **five repository interfaces**:

1. `IUserCredentialRepository`
2. `IUserRoleRepository`
3. `IPermissionRepository`
4. `IEmployeeSecureDataRepository`
5. `IAuditLogRepository`

If you are integrating with Succession Planning too, add:

6. `ISuccessionPlanRepository`

That is enough for a clean OOAD design, easy integration, and a realistic minimal implementation.
