# InsureGuard — LAB 01: Secure Insurance Customer Portal

**Level:** Intermediate–Advanced  
**Track:** Java / Spring Boot / Application Security  
**Focus:** Customer registration, authentication, authorization, and security monitoring  
**Project type:** Practical apprenticeship project

> **Credential design update:** Customer profile data and login credentials are separate entities. The `CustomerCredential` record stores the normalized login email and password hash; the `Customer` record stores profile and account information.

---

## 1. Business scenario

An insurance company wants a secure customer portal. Customers must be able to register, sign in, and access their own insurance information. Administrators need separate permissions to manage customer records.

The company also needs enough security evidence to investigate suspicious activity. The application must therefore do more than validate a username and password: it must protect accounts, enforce permissions, record important security events, and support incident investigation.

The system will be called **InsureGuard**.

## 2. Learning objectives

By completing this lab, you should be able to:

- Design a Spring Boot application with a clear package structure.
- Connect Spring Boot to PostgreSQL using Spring Data JPA.
- Model customer and security-related data with JPA entities.
- Validate registration and login requests.
- Hash passwords securely using Argon2id or another approved adaptive password-hashing algorithm.
- Implement authentication and session management with Spring Security.
- Protect state-changing browser requests against CSRF.
- Apply role-based access control for `CUSTOMER` and `ADMIN` users.
- Record authentication and account-security events without logging secrets.
- Write unit and integration tests with JUnit 5.
- Perform an authorized security review of your own local application.

## 3. Technology stack

| Technology | Responsibility |
|---|---|
| Java | Backend programming language |
| Spring Boot | Application framework |
| Spring Security | Authentication, authorization, and session security |
| Spring Data JPA | Database persistence |
| PostgreSQL | Relational database |
| Jakarta Validation | Request validation |
| Maven | Build and dependency management |
| HTML and CSS | Frontend structure and styling |
| JavaScript | Frontend-to-backend communication |
| JUnit 5 | Automated testing |

Use a supported Spring Boot release compatible with your Java version. If you already have a Spring Boot project, check its current version before changing dependencies.

## 4. Functional requirements

### 4.1 Customer registration

A customer must be able to submit:

- Full name
- Email address
- Password

The application must:

1. Validate all required fields on the server.
2. Normalize the sign-in email consistently and store it in `customer_credentials` before checking uniqueness.
3. Reject an email address that is already registered.
4. Enforce a strong password policy.
5. Reject commonly used or known-compromised passwords using an appropriate password blocklist.
6. Hash the password before saving it in `customer_credentials`; store profile data separately in `Customer`.
7. Assign the customer role on the server; never accept a role from the public registration request.
8. Return a safe response that does not expose internal errors or database details.

**Password policy for this lab:**

- Require at least 15 characters for password-only authentication.
- Allow long passphrases and spaces.
- Support at least 64 characters where the chosen hashing implementation permits it.
- Reject known-compromised or commonly used passwords.
- Do not impose arbitrary composition rules such as requiring a specific mixture of uppercase letters, digits, and symbols.
- Never store, print, or log plaintext passwords.

Check the selected password-hashing algorithm's input limits. Do not silently truncate passwords.

### 4.2 Customer login

A registered customer must be able to sign in using their email and password.

The application must:

1. Verify credentials through Spring Security.
2. Return a generic authentication failure message.
3. Apply rate limiting or progressive delays to repeated failures.
4. Create a fresh authenticated session after successful authentication.
5. Protect session cookies with appropriate attributes.
6. Prevent session fixation.
7. Require additional authentication for sensitive or high-risk actions.
8. Record relevant login outcomes in the security audit trail.

### 4.3 Logout and session management

The application must:

- Provide a logout endpoint.
- Invalidate the server-side session on logout.
- Clear the authentication context.
- Ensure an invalidated session cannot access protected endpoints.
- Apply an appropriate idle timeout and session lifetime.
- Avoid storing session identifiers or authentication tokens in browser local storage.

### 4.4 Roles and authorization

The application must support at least these roles:

| Role | Permissions |
|---|---|
| `CUSTOMER` | View their own profile and permitted insurance information |
| `ADMIN` | Access approved administration functions |

A customer must not be able to view or modify another customer's information by changing an identifier in a URL or API request. Enforce authorization on the backend, not only in the frontend.

## 5. Security requirements

| Area | Requirement |
|---|---|
| Transport | Use HTTPS outside local development |
| Password storage | Use Argon2id or another approved adaptive password hash with unique salts |
| Input validation | Validate all untrusted input on the server |
| Authentication | Use Spring Security authentication facilities |
| CSRF | Protect state-changing cookie-authenticated requests |
| Sessions | Rotate session identifiers after authentication and invalidate sessions on logout |
| Cookies | Use `HttpOnly`, `Secure` in HTTPS deployments, and an appropriate `SameSite` policy |
| Authorization | Enforce role and resource-level permissions on every protected request |
| Rate limiting | Limit repeated authentication and recovery attempts |
| Error handling | Do not expose stack traces, SQL details, or account-enumeration clues |
| Logging | Never record passwords, MFA codes, reset tokens, or raw session credentials |
| Audit protection | Restrict access to audit records and protect them from tampering |
| Secrets | Keep database credentials and signing secrets outside source control |

Do not treat IP address or browser fingerprint information as proof of a person's identity. Use collected security signals proportionately and in accordance with applicable privacy requirements.

## 6. Improved customer identity and credential design

Do not treat a customer's profile and authentication secrets as the same thing. InsureGuard will use a separate `Customer` table for profile information and a `customer_credentials` table for sign-in information. This separation makes it easier to control access to password hashes and credential lifecycle data.

### 6.1 `Customer` — customer profile

| Column | Suggested type | Notes |
|---|---|---|
| `customer_id` | UUID | Primary key; generated by the backend |
| `full_name` | VARCHAR(120) | Required; validated server-side |
| `phone_number` | VARCHAR(20), nullable | Optional; normalize and validate if collected |
| `account_status` | VARCHAR(30) | `PENDING`, `ACTIVE`, `SUSPENDED`, or `CLOSED` |
| `created_at` | TIMESTAMP WITH TIME ZONE | Set by the backend |
| `updated_at` | TIMESTAMP WITH TIME ZONE | Updated by the backend |

The profile table does not contain a plaintext password or password hash. Do not return JPA entities directly from REST controllers; return response DTOs containing only approved fields.

### 6.2 `customer_credentials` — authentication credentials

| Column | Suggested type | Notes |
|---|---|---|
| `credential_id` | UUID | Primary key |
| `customer_id` | UUID | Required unique foreign key to `Customer` (one-to-one) |
| `login_email` | VARCHAR(254) | Required; normalized and unique; used as the sign-in identifier |
| `password_hash` | VARCHAR(255) | Required; adaptive password hash only, never plaintext |
| `credential_status` | VARCHAR(30) | `PENDING_VERIFICATION`, `ACTIVE`, or `DISABLED` |
| `email_verified_at` | TIMESTAMP WITH TIME ZONE, nullable | Set only after successful verification |
| `password_changed_at` | TIMESTAMP WITH TIME ZONE | Set by the backend after a password change |
| `password_reset_required` | BOOLEAN | Used for controlled administrative or recovery workflows |
| `last_successful_login_at` | TIMESTAMP WITH TIME ZONE, nullable | Optional account-security metadata |
| `created_at` | TIMESTAMP WITH TIME ZONE | Credential creation time |
| `updated_at` | TIMESTAMP WITH TIME ZONE | Last credential update time |

**Important design rules:**

- Normalize the login email consistently (for example, trim whitespace and lowercase it) before checking uniqueness or saving it. Do not apply provider-specific transformations such as removing dots or plus-tags.
- Enforce uniqueness in PostgreSQL as well as in the service layer. The database constraint is the final protection against concurrent duplicate registrations.
- Store only an Argon2id password hash using a unique salt and a maintained password-hashing library. Never encrypt passwords for later recovery and never log submitted passwords.
- Require at least 15 characters when password is the sole authentication factor. Support long passphrases (at least 64 characters where feasible), spaces, and Unicode. Reject common or known-compromised passwords. Avoid arbitrary composition rules.
- Never silently truncate a password. Confirm the chosen password-hashing implementation's input behavior and test long Unicode input.
- Do not store failed-login counters as the sole rate-limiting control in this table. Apply rate limits using account and network signals through a suitable rate-limiting service (such as a shared cache in a multi-instance deployment), and avoid permanent lockouts that attackers could use to deny customers access.
- A credential status is not a replacement for the customer's overall account status. Authentication must check both the customer account and credential state.

### 6.3 `customer_roles` — authorization

| Column | Suggested type | Notes |
|---|---|---|
| `role_id` | UUID or BIGINT | Primary key |
| `customer_id` | UUID | Foreign key to `Customer` |
| `role_name` | VARCHAR(30) | For example: `CUSTOMER` or `ADMIN` |

Do not allow public registration to assign privileged roles. Assign the default `CUSTOMER` role on the server. Administrative role changes must be restricted and audited.

### 6.4 `login_audit` — security evidence

| Column | Suggested type | Notes |
|---|---|---|
| `audit_id` | UUID | Primary key |
| `customer_id` | UUID, nullable | May be unknown for unrecognized accounts |
| `event_type` | VARCHAR(50) | For example: `LOGIN_SUCCESS`, `LOGIN_FAILURE`, `LOGOUT`, `PASSWORD_RESET_REQUESTED` |
| `event_time` | TIMESTAMP WITH TIME ZONE | Event timestamp in UTC |
| `source_ip` | VARCHAR(45), nullable | Collect only when justified and protect access |
| `device_information` | VARCHAR(500), nullable | Minimize collected detail |
| `result` | VARCHAR(30) | For example: `SUCCESS`, `DENIED` |
| `correlation_id` | VARCHAR(100) | Connect related request and audit events |

Never include submitted passwords, MFA codes, reset tokens, raw session IDs, or authentication cookies in audit records. Restrict access and protect audit records from tampering.

### 6.5 `mfa_credentials` — additional authentication

| Column | Suggested type | Notes |
|---|---|---|
| `mfa_id` | UUID | Primary key |
| `customer_id` | UUID | Foreign key to `Customer` |
| `method` | VARCHAR(30) | For example: `PASSKEY` or an approved authenticator method |
| `credential_reference` | VARCHAR(255) | Reference to protected credential material; never expose private secrets |
| `enabled_at` | TIMESTAMP WITH TIME ZONE, nullable | Activation time |
| `last_used_at` | TIMESTAMP WITH TIME ZONE, nullable | Last successful use |

Prefer phishing-resistant authentication such as passkeys where supported. Protect any authenticator secrets with appropriate encryption and key management; never log them.

### 6.6 `password_reset_tokens` — account recovery

| Column | Suggested type | Notes |
|---|---|---|
| `reset_id` | UUID | Primary key |
| `customer_id` | UUID | Foreign key to `Customer` |
| `token_hash` | VARCHAR(255) | Hash of a cryptographically random, high-entropy token; never store the raw token |
| `created_at` | TIMESTAMP WITH TIME ZONE | Creation time |
| `expires_at` | TIMESTAMP WITH TIME ZONE | Short expiry window |
| `used_at` | TIMESTAMP WITH TIME ZONE, nullable | Non-null means the token has been consumed |

Reset tokens must be single-use, time-limited, generated securely, and invalidated after use or when a new reset token is issued. Responses to recovery requests should not reveal whether an email is registered.

### 6.7 Sessions

For this lab, prefer Spring Security's server-managed HTTP session. Do not create a second session mechanism unless there is a specific requirement. If an application-managed session inventory is needed for administration, do not store raw session credentials; store a safe reference or keyed hash and synchronize revocation with the actual session store.

### 6.8 Entity relationship overview

```text
Customer 1 -------- 1 CustomerCredential
   |
   |--- many CustomerRole
   |--- many LoginAuditEvent
   |--- many MfaCredential
   |--- many PasswordResetToken
```

The exact cardinality for MFA and roles depends on the implementation. A customer may have more than one MFA method and may have more than one assigned role, but public registration must never grant administrative access.

### 6.9 Suggested Java entity responsibilities

- `Customer`: profile details, account status, and creation/update timestamps.
- `CustomerCredential`: normalized login email, password hash, verification status, and credential lifecycle timestamps.
- `CustomerRole`: server-assigned authorization role.
- `LoginAuditEvent`: security event metadata, not secrets.
- `MfaCredential`: reference and metadata for an enrolled MFA method.
- `PasswordResetToken`: hash, expiry, and consumption state for a recovery token.

Use enums for status and role values with `@Enumerated(EnumType.STRING)`. Keep password hashes out of API response DTOs and avoid generated `toString()` methods that could accidentally print credential fields. Do not use `@Data` blindly on entities containing credentials.

## 7. API endpoint requirements

| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| `GET` | `/api/auth/csrf` | Obtain CSRF token | Public |
| `POST` | `/api/auth/register` | Register a customer | Public, rate-limited |
| `POST` | `/api/auth/login` | Authenticate a customer | Public, rate-limited |
| `POST` | `/api/auth/logout` | End the current session | Authenticated |
| `GET` | `/api/auth/me` | Get current account summary | Authenticated |
| `POST` | `/api/auth/mfa/verify` | Verify an MFA challenge | Pending-authentication flow |
| `POST` | `/api/auth/password/change` | Change password | Authenticated, re-authentication as appropriate |
| `POST` | `/api/auth/password/forgot` | Request password recovery | Public, rate-limited |
| `POST` | `/api/auth/password/reset` | Complete password recovery | Valid reset token |
| `GET` | `/api/admin/customers` | List permitted customer records | `ADMIN` only |

The exact response codes and response bodies should be documented and tested. Do not expose internal exception messages to clients.

## 8. Suggested project structure

```text
InsureGuard/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/insureguard/
│   │   │   ├── InsureGuardApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── security/
│   │   │   ├── audit/
│   │   │   └── exception/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/insureguard/
└── frontend/
    ├── index.html
    ├── register.html
    ├── login.html
    ├── dashboard.html
    ├── css/
    └── js/
```

## 9. Security investigation scenarios

Use synthetic accounts and your own local or authorized test environment.

| Scenario | Questions to investigate | Expected control |
|---|---|---|
| Repeated failed logins | Which account or source is receiving repeated attempts? When did it occur? | Rate limiting, event recording, alerting |
| Successful login from an unfamiliar context | Is the activity unusual? Was additional verification required? | Risk-based checks and MFA |
| Password reset request | Was the request legitimate? Was the token single-use and time-limited? | Secure recovery workflow |
| Unauthenticated API request | Which endpoint rejected the request? | Backend authentication enforcement |
| Customer requests another customer's record | Was resource ownership checked? | Resource-level authorization |
| Session used after logout | Was the session invalidated? | Session invalidation and test coverage |
| Unauthorized role change | Who performed the change and was it approved? | Privileged authorization and audit trail |

For every investigation, preserve relevant logs, record a timeline, document affected resources, and note containment and corrective actions. Audit records should be access-controlled and protected against unauthorized modification.

## 10. Automated testing requirements

Use JUnit 5 and Spring Security test support.

### Registration tests

1. Valid registration succeeds.
2. Duplicate email registration is rejected.
3. Missing required fields are rejected.
4. Invalid email input is rejected.
5. Weak or blocklisted passwords are rejected.
6. The password stored in the database is a hash, not the submitted password.
7. The public registration request cannot assign an `ADMIN` role.

### Login and session tests

1. Correct credentials authenticate successfully.
2. Incorrect credentials are rejected with a generic response.
3. Repeated attempts are limited.
4. A successful login creates an authenticated session.
5. The session identifier is rotated after authentication.
6. Logout invalidates the session.
7. The old session cannot access protected resources after logout.
8. CSRF-protected state-changing requests reject missing or invalid tokens.

### Authorization tests

1. An anonymous user cannot access customer-only endpoints.
2. A customer cannot access administrator endpoints.
3. A customer cannot view another customer's profile by changing a resource identifier.
4. An administrator can access only the functions assigned to the administrator role.

## 11. Phased implementation plan

### Phase 1 — Project setup and database

- Create the Spring Boot project.
- Configure Maven dependencies.
- Create the PostgreSQL database.
- Configure environment-based database credentials.
- Create the package structure.
- Implement the `Customer` profile entity and repository.
- Implement the `CustomerCredential` entity and repository with a one-to-one customer relationship.
- Add database uniqueness constraints for the normalized login email and customer relationship.
- Verify the database connection.

**Deliverable:** A running application connected to PostgreSQL, with the customer table created using a development-safe schema strategy.

### Phase 2 — Registration

- Create registration DTOs.
- Add server-side validation.
- Implement password policy checks.
- Configure password hashing.
- Implement the registration service and endpoint.
- Add duplicate-email handling.
- Write registration tests.

**Deliverable:** A customer can register, and only a password hash is stored.

### Phase 3 — Authentication and sessions

- Configure Spring Security.
- Implement user lookup for authentication.
- Implement login and logout.
- Configure CSRF protection.
- Configure session cookie attributes and session timeout.
- Add authentication rate limiting.
- Write login and session tests.

**Deliverable:** Customers can sign in and out using protected server-managed sessions.

### Phase 4 — Authorization

- Implement customer and administrator roles.
- Protect administrator endpoints.
- Enforce resource ownership.
- Test access boundaries.

**Deliverable:** Customers can only access information they are authorized to view.

### Phase 5 — Security monitoring

- Create a security event model.
- Record login successes and failures.
- Add correlation identifiers.
- Create alert rules for suspicious patterns.
- Restrict access to logs and audit records.
- Document incident investigation steps.

**Deliverable:** The team can reconstruct relevant authentication events without exposing credentials.

### Phase 6 — MFA, recovery, and security review

- Add a secure MFA method, preferably phishing-resistant where supported.
- Implement account recovery with single-use, expiring tokens.
- Add password-change protections.
- Review dependencies and application configuration.
- Run automated tests and an authorized security assessment.
- Document findings and remediation.

**Deliverable:** A tested authentication foundation ready for a formal pre-production security review.

## 12. LAB 01 — First practical assignment

### Task: Create the project, customer profile, and credential entities

Before implementing login, complete the foundation.

Requirements:

- [ ] Create the Spring Boot project.
- [ ] Create the PostgreSQL database.
- [ ] Add the required Maven dependencies.
- [ ] Create the package structure.
- [ ] Implement the `Customer` entity.
- [ ] Add a UUID primary key.
- [ ] Add full name, email, password hash, account status, and timestamps.
- [ ] Add an appropriate unique constraint for normalized email.
- [ ] Configure the database connection using environment variables.
- [ ] Run the application and verify the connection.

### Challenge

Implement `Customer.java` yourself before looking for a complete solution. Be prepared to explain:

1. Why should customer profile data and authentication credentials be stored separately?
2. Why is a UUID suitable for the customer identifier?
3. Why should the credential entity contain `passwordHash` rather than `password`?
4. Why must normalized login-email uniqueness be enforced by the database as well as the service?
5. Why should customer account status and credential status be separate?
6. Why should timestamps use an unambiguous time representation?

### Submission

Submit:

- `Customer.java`
- `CustomerCredential.java`
- `application.properties` with secrets removed
- `pom.xml`
- A screenshot or output showing a successful database connection

Do not include real customer information, passwords, database credentials, API keys, or other secrets in your submission.

## 13. Definition of done

LAB 01 is complete when:

- The application starts successfully.
- PostgreSQL connectivity is verified.
- The customer and credential entities map correctly to the database.
- The credential-to-customer relationship is one-to-one.
- The schema has the expected primary keys, foreign keys, and uniqueness constraints.
- No secrets are committed to source control.
- The code is committed to a Git repository.
- The developer can explain the entity design and database constraints.

## 14. Reference material

Use official documentation when implementing each phase:

- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/reference/)
- [Spring Security Reference Documentation](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA Reference Documentation](https://docs.spring.io/spring-data/jpa/reference/)
- [OWASP Application Security Verification Standard](https://owasp.org/www-project-application-security-verification-standard/)
- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [OWASP Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html)
- [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html)
- [NIST Digital Identity Guidelines](https://pages.nist.gov/800-63-4/)

---

**Project:** InsureGuard  
**Lab:** 01 — Secure Insurance Customer Portal  
**Next milestone:** Submit the `Customer` entity for code review.
