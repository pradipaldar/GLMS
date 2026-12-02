# GLMS Integrated Backend

**Package root:** `com.glms`  
**Application:** one Spring Boot application  
**Java:** 21  
**Spring Boot:** 4.1.2 (standardized from the supplied projects)  
**Database:** Oracle  
**Port:** 8080

This project consolidates the four uploaded backend modules into one Maven application:

1. Scheme Master
2. Customer Master
3. Account Master
4. Component Master

The Customer Master and Account Master sources were supplied together in one ZIP. No frontend is included; this is a backend-only project.

## 1. Architecture

```text
com.glms
├── GlmsApplication.java
├── auth/                 # Login, current user, password hash utility
├── security/             # One JWT service, filter and SecurityFilterChain
├── scheme/               # Scheme Master + Scheme Maker/Checker
├── customer/             # Customer Master + Customer Maker/Checker
│   └── account/          # Account Master
└── component/            # Component Master
```

All modules share one Oracle datasource and one JWT implementation. The JWT contains the user's roles and module grants. Each module route requires its corresponding module grant; write and approval methods additionally enforce roles.

## 2. Important implementation boundary

This is an integration of the four supplied source projects, not a claim that all 15 planned GLMS modules or every requirement in the PRD are complete.

The supplied PRD is a functional specification. It describes 15 Master modules and additional transaction, payment, workflow, reporting, notification, audit and integration capabilities. The uploaded source projects implement only the four modules listed above, with some gaps noted below.

Before any bank/production deployment, the bank's technical/security team must review and approve the implementation, database DDL, access matrix, secrets, encryption, audit retention, operational controls and integration contracts.

## 3. Database setup

Execute scripts in SQL Developer while connected to the intended UFC schema. Run each script only once after checking whether the objects already exist.

Recommended order:

1. `database/security/00_glms_security.sql`
2. `database/scheme/01_scheme_master.sql` (skip/reconcile if `SCHEME_MASTER` and `SEQ_SCHEME_MASTER` already exist)
3. `database/customer/01_customer_master.sql`
4. `database/account/01_account_master.sql`
5. `database/component/01_component_master.sql`
6. `database/scheme/02_scheme_master_procedures.sql`
7. `database/scheme/03_scheme_maker_checker.sql`

The Scheme Master base DDL is provided as an installation baseline derived from the Scheme DTO, validation and stored-procedure contract in the uploaded source. If your existing UFC `SCHEME_MASTER` definition differs, preserve the bank-approved definition and reconcile the procedure signatures before running the procedure script.

Customer, Account and Component table definitions are kept in separate module folders. The original table names and sequences are retained.

Module-specific SQL query files are under `src/main/resources`: `scheme-master-queries.properties`, `customer-queries.properties`, `account-queries.properties` and `component-queries.properties`.

### Tables supplied

| Module | Main tables |
|---|---|
| Security | `GLMS_USER`, `GLMS_USER_ROLE`, `GLMS_USER_MODULE` |
| Scheme | `SCHEME_MASTER`, `SCHEME_MASTER_APPROVAL`, `SCHEME_MASTER_AUDIT` |
| Customer | `UFC_CUSTOMER`, `UFC_CUSTOMER_APPROVAL`, `UFC_CUSTOMER_AUDIT` |
| Account | `UFC_ACCOUNT`, `UFC_ACCOUNT_AUDIT` |
| Component | `UFC_COMPONENT_MASTER`, `UFC_COMPONENT_SCHEME_MAP`, `UFC_COMPONENT_CUSTOMER_MAP`, `UFC_COMPONENT_SUBCOMPONENT_MAP`, `UFC_COMPONENT_APPROVAL` |

The Scheme approval script references the existing `SCHEME_MASTER(ID)` primary key. Run the base Scheme script first if that table does not already exist.

## 4. Configure environment variables

Do not commit database credentials or JWT secrets.

Windows PowerShell (current terminal only):

```powershell
$env:DB_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1"
$env:DB_USERNAME = "UFC"
$env:DB_PASSWORD = "YOUR_ORACLE_PASSWORD"
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
$env:JWT_ISSUER = "glms"
$env:JWT_EXPIRATION_MINUTES = "30"
```

Replace the DB URL with the bank-approved Oracle service URL. Keep the generated JWT secret private and use the same secret across all application instances that must validate the tokens.

## 5. Provision initial users

The application does not create a default administrator or hard-code a bank user. The initial user provisioning is a database-administrator task.

1. Run `com.glms.auth.util.PasswordHashGenerator` as a Java Application. Prefer a terminal so password input is hidden; the IDE console fallback may echo the input. Enter a password of at least 12 characters and copy the BCrypt hash printed by the utility.
2. Insert a user using the generated hash:

```sql
INSERT INTO GLMS_USER
    (USER_ID, USERNAME, PASSWORD_HASH, STATUS, FAILED_LOGIN_ATTEMPTS, CREATED_AT)
VALUES
    (SEQ_GLMS_USER.NEXTVAL, 'maker01', '<PASTE_BCRYPT_HASH>', 'ACTIVE', 0, SYSTIMESTAMP);

COMMIT;
```

3. Assign role(s):

```sql
INSERT INTO GLMS_USER_ROLE (USER_ID, ROLE_CODE, STATUS)
SELECT USER_ID, 'MAKER', 'ACTIVE'
FROM GLMS_USER
WHERE USERNAME = 'maker01';
```

4. Assign module access. Use only the modules that this user is authorized to access:

```sql
INSERT INTO GLMS_USER_MODULE (USER_ID, MODULE_CODE, STATUS)
SELECT USER_ID, 'SCHEME_MASTER', 'ACTIVE' FROM GLMS_USER WHERE USERNAME = 'maker01';

INSERT INTO GLMS_USER_MODULE (USER_ID, MODULE_CODE, STATUS)
SELECT USER_ID, 'CUSTOMER_MASTER', 'ACTIVE' FROM GLMS_USER WHERE USERNAME = 'maker01';

INSERT INTO GLMS_USER_MODULE (USER_ID, MODULE_CODE, STATUS)
SELECT USER_ID, 'ACCOUNT_MASTER', 'ACTIVE' FROM GLMS_USER WHERE USERNAME = 'maker01';

INSERT INTO GLMS_USER_MODULE (USER_ID, MODULE_CODE, STATUS)
SELECT USER_ID, 'COMPONENT_MASTER', 'ACTIVE' FROM GLMS_USER WHERE USERNAME = 'maker01';

COMMIT;
```

Create separate Maker and Checker/Approver users. Do not assign both roles to one user for a real Maker–Checker workflow. A user's module dashboard is represented by the `modules` list returned from login and `/api/v1/auth/me`.

Supported roles: `MAKER`, `CHECKER`, `APPROVER`, `ADMIN`, `VIEWER`.

Supported module codes: `SCHEME_MASTER`, `CUSTOMER_MASTER`, `ACCOUNT_MASTER`, `COMPONENT_MASTER`.

## 6. Run in Eclipse

Prerequisites: JDK 21 and Maven 3.9+.

1. Extract the ZIP.
2. Eclipse → **File → Import → Maven → Existing Maven Projects**.
3. Select the extracted `GLMS_Final_Backend` folder.
4. Finish and wait for Maven dependency resolution.
5. Set the environment variables above in **Run Configurations → Environment**.
6. Run `com.glms.GlmsApplication` as **Spring Boot App** (or Java Application).
7. Confirm the application starts on port `8080`.

Command line:

```bash
mvn clean test
mvn clean package
java -jar target/glms-integrated-backend-1.0.0.jar
```

Health endpoint: `GET http://localhost:8080/actuator/health`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

## 7. Authentication API

### Login

`POST /api/v1/auth/login`

```json
{
  "username": "maker01",
  "password": "YOUR_PASSWORD"
}
```

The response contains `accessToken`, `tokenType`, `expiresInSeconds`, `username`, `roles` and `modules`.

### Current user / module dashboard

`GET /api/v1/auth/me`

Header:

```http
Authorization: Bearer <accessToken>
```

Use the returned module codes to show the corresponding module cards in the frontend. The backend independently checks module grants on every module route.

Login lockout: five consecutive failed password attempts trigger a 15-minute lock. A successful login resets the counter.

## 8. API routes retained from supplied modules

| Module | Method | Endpoint |
|---|---|---|
| Scheme | POST | `/api/v1/scheme-master/draft` |
| Scheme | POST | `/api/v1/scheme-master/{id}/submit` |
| Scheme | POST | `/api/v1/scheme-master/{id}/modify` |
| Scheme | GET | `/api/v1/scheme-master` |
| Scheme | GET | `/api/v1/scheme-master/{id}` |
| Scheme approvals | GET | `/api/v1/scheme-approvals/pending` |
| Scheme approvals | POST | `/api/v1/scheme-approvals/{approvalId}/approve` |
| Scheme approvals | POST | `/api/v1/scheme-approvals/{approvalId}/reject` |
| Customer | POST | `/api/v1/customers/draft` |
| Customer | PUT | `/api/v1/customers/{id}/draft` |
| Customer | POST | `/api/v1/customers/{id}/submit` |
| Customer | POST | `/api/v1/customers/{id}/modify` |
| Customer | GET | `/api/v1/customers/search` |
| Customer approvals | GET | `/api/v1/approvals/pending` |
| Customer approvals | POST | `/api/v1/approvals/{requestId}/approve` |
| Customer approvals | POST | `/api/v1/approvals/{requestId}/reject` |
| Account | POST | `/api/v1/accounts` |
| Account | GET | `/api/v1/accounts/{id}` |
| Account | GET | `/api/v1/accounts/search` |
| Account | GET | `/api/v1/accounts/pending` |
| Account | PUT | `/api/v1/accounts/{id}/decision` |
| Component | POST | `/api/v1/components/draft` |
| Component | PUT | `/api/v1/components/{id}/draft` |
| Component | POST | `/api/v1/components/{id}/submit` |
| Component | GET | `/api/v1/components/{id}` |
| Component | GET | `/api/v1/components/search` |

Every protected request must send `Authorization: Bearer <accessToken>`.

## 9. Important gaps to close before production

These are source/PRD boundaries, not hidden assumptions:

- Account Master uses `CBS_VALIDATION_PENDING_INTEGRATION` in the supplied service; live CBS account validation is not implemented.
- Customer deactivation blocker integration is supplied as a no-op provider; Account/pending-item checks must be implemented before enabling deactivation in production.
- Scheme document storage in the supplied DTO is a string field (normally a document reference/path); multipart upload, file type enforcement and 25 MB storage are not implemented here.\n- The supplied Customer project deliberately excludes Scheme–Customer linkage APIs. The PRD describes effective-dated Scheme–Customer mapping; this still needs a dedicated implementation.
- Component Master currently supports draft, edit draft, submit, get and search. Checker approve/reject, activate/deactivate, audit history and full sub-component maintenance are not supplied.
- The PRD also describes the other 11 Master modules and transaction/payment, reporting, notification, audit and external integration capabilities. They are not included in this four-module integration.
- Account table currently stores Customer IDs and Scheme codes in string-list columns; this is the supplied implementation, not a normalized relational mapping design.
- The existing module audit tables are not a complete implementation of all seven PRD audit streams.
- The account decision endpoint now uses the authenticated JWT subject as the checker identity; caller-supplied actor identity is not trusted.

## 10. Verification status

The source ZIPs have been inspected and consolidated, package roots and duplicate application/security configurations have been standardized, and actor attribution has been tightened for the Account and Component APIs.

A Maven executable and an Oracle test connection were not available in the build workspace used to prepare this ZIP. Therefore, a successful Maven compile, Oracle DDL execution, stored-procedure validation and end-to-end API test are **not yet certified**. Run `mvn clean test` and validate the SQL scripts in a non-production Oracle schema before manager demonstration or deployment.


## Package architecture: Hybrid Layered Architecture

Root package: `com.glms`

- `config` and `security`: shared application configuration and JWT infrastructure
- `controller/<module>`: REST controllers by module
- `service/<module>`: business services by module
- `repository/<module>`: database access by module
- `dto/<module>`: request and response DTOs by module
- `entity/<module>`: entities by module
- `enums/<module>` and `exception/<module>`: module-specific types
- `common`: shared cross-module functionality
- `util`: shared utilities

Account Master is separated from Customer Master in every layer.
