# HRMS Data Security Subsystem

Runnable Java project for the `Data Security` subsystem of the HRMS OOAD project.

This repository is meant to be shared with other subsystem teams so they can clone it, read the integration contracts, and connect their own Java subsystems to the security layer without guessing the ownership or flow.

## What this repo contains

- Java service interfaces for authentication, authorization, encryption, and audit logging
- Java repository interfaces for database-side integration
- Simple in-memory implementations so the subsystem can run as a demo
- A Java Swing dashboard that demonstrates the integration flow
- A short subsystem design/specification document
- A live integration path to the DB team's packaged JAR

## Integrated subsystems

This security subsystem is organized to integrate with these subsystems:

1. `Employee Database Management`
2. `Employee Self-Service Portal`
3. `Succession Planning`
4. `HR Analytics & Reporting`

## Architecture

### Core service interfaces owned by the Data Security team

- `IAuthenticationService`
- `IAuthorizationService`
- `IEncryptionService`
- `IAuditService`

### Repository interfaces expected from the DB / persistence side

- `IUserCredentialRepository`
- `IUserRoleRepository`
- `IPermissionRepository`
- `IEmployeeSecureDataRepository`
- `IAuditLogRepository`
- `ISuccessionPlanRepository`

### Package layout

- `com.hrms.app`
  - application bootstrap and demo wiring
- `com.hrms.ui`
  - Java Swing frontend for the subsystem demo
- `com.hrms.security.interfaces`
  - main service contracts exposed to other subsystems
- `com.hrms.security.repository`
  - persistence contracts
- `com.hrms.security.repository.memory`
  - simple in-memory demo implementations
- `com.hrms.security.service`
  - service implementations
- `com.hrms.security.model`
  - shared models used by contracts
- `com.hrms.integration.db`
  - adapters that connect this subsystem to the DB team's JAR

## Integration guide for other teams

### 1. Employee Database Management team

Use:
- `IAuthorizationService.authorize(...)`
- `IEncryptionService.encrypt(...)`
- `IEncryptionService.decrypt(...)`
- `IAuditService.logAccess(...)`

Typical flow:
- Ask authorization before reading or updating protected employee records
- Encrypt sensitive fields before persistence
- Decrypt only when an authorized user accesses the data
- Log every successful or denied access

### 2. Employee Self-Service Portal team

Use:
- `IAuthenticationService.authenticate(...)`
- `IAuthenticationService.validateToken(...)`
- `IAuthorizationService.authorize(...)`
- `IAuditService.logAccess(...)`

Typical flow:
- Login through authentication service
- Validate token/session before secured actions
- Authorize profile update or profile read actions
- Write audit logs for important user actions

### 3. Succession Planning team

Use:
- `IAuthorizationService.authorize(...)`
- `IEncryptionService.encrypt(...)`
- `IEncryptionService.decrypt(...)`
- `IAuditService.logAccess(...)`
- `ISuccessionPlanRepository`

Typical flow:
- Check access before viewing or updating succession plans
- Encrypt readiness notes, HR comments, and development notes
- Persist protected succession data through `ISuccessionPlanRepository`
- Audit every access to succession records

### 4. HR Analytics & Reporting team

Use:
- `IAuthorizationService.authorize(...)`
- `IEncryptionService.mask(...)`
- `IAuditService.logAccess(...)`

Typical flow:
- Authorize dashboard views and report export operations
- Mask sensitive values before rendering charts, tables, or downloadable reports
- Audit report views and exports

## Ownership summary

- The `Data Security` team owns service interfaces and service implementations.
- The `DB` team can implement repository interfaces against the real database.
- Other subsystem teams should call the security service interfaces rather than creating their own security logic.

## Design quality

The internal implementation now demonstrates common OOAD patterns and principles without changing the published subsystem interfaces:

- `Adapter`
  - `com.hrms.integration.db.*` adapts the DB team's JAR services into this subsystem's own interfaces
- `Abstract Factory / Factory Method`
  - `com.hrms.app.bootstrap.SecurityModuleFactory`
  - `DbJarSecurityModuleFactory`
  - `InMemorySecurityModuleFactory`
- `Facade`
  - `SecurityDemoFacade` acts as the controller/facade for UI-triggered subsystem flows
- `Protected Variations / Indirection`
  - `SecurityModuleFactoryProvider` shields the app from concrete runtime bootstrapping choices

GRASP / SOLID improvements:

- `Single Responsibility`
  - `SecuritySubsystemContext` now focuses on holding assembled dependencies instead of building everything inline
- `Open/Closed`
  - new runtime sources can be added by introducing another `SecurityModuleFactory`
- `Dependency Inversion`
  - UI and app flow still depend on service interfaces, not DB JAR concrete classes
- `High Cohesion`
  - demo data creation, runtime assembly, DB adaptation, and UI flow are separated into focused classes

## Runnable demo

This repo includes a small Java Swing application to demonstrate the subsystem and show how integrations should behave.

Main class:
- `com.hrms.app.HrmsSecurityApplication`

The demo includes buttons to simulate:
- Self-Service login
- Employee Database access
- Succession Planning access
- HR Analytics dashboard access

When `libs/hrms-database-all.jar` is present, the app now prefers the DB team's real implementations for:
- authentication
- authorization
- encryption
- audit logging
- HR analytics employee queries
- succession pool access

If the JAR is missing or fails to initialize, the app falls back to in-memory demo mode.

## Run locally

### Option 1: Compile with `javac`

From PowerShell in the project root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse .\src\main\java -Filter *.java | ForEach-Object { $_.FullName }
javac -cp .\libs\hrms-database-all.jar -d out $files
java -cp "out;.\libs\hrms-database-all.jar" com.hrms.app.HrmsSecurityApplication
```

### Option 2: Use the Maven file in your IDE

A `pom.xml` is included so teammates can import this repo into IntelliJ or Eclipse as a Maven project.

## DB JAR integration

The DB team's JAR is currently expected at:

- `libs/hrms-database-all.jar`

This project integrates against these JAR-provided packages:

- `com.hrms.db.facade.HRMSDatabaseFacade`
- `com.hrms.db.factory.RepositoryFactory`
- `com.hrms.db.repositories.security.*`
- `com.hrms.db.repositories.hranalytics.EmployeeService`
- `com.hrms.db.repositories.succession.ISuccessionPoolRepository`

The app uses those through adapters in `com.hrms.integration.db`, so your subsystem interfaces remain stable even when the backing implementation comes from the external DB module.

When this JAR is present and initializes successfully:
- the app creates/uses a local `hrms.db` SQLite file at runtime
- the demo switches to `DB_JAR` mode automatically
- the current login simulation uses the smoke-test credentials exposed by the DB module:
  - username: `smoke.emp001@example.com`
  - password: `SMOKE_TOKEN_001`

## Important note

The current implementation is intentionally simple and demo-oriented:

- repositories are in-memory
- encryption is placeholder logic for demonstration
- authentication is simplified

This is enough for OOAD integration, interface design, and subsystem coordination. Teams can later replace the in-memory implementations with real database-backed ones.
