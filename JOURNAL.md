# Gullak Wallet – Development Journal

## Gullak Wallet – Project Checklist

### Week 1 – Core Wallet
- LDAP Registration
- LDAP Login
- JWT Generation & Verification
- Account Creation API
- Account Details API
- Transfer API
- Account Statement API
- PostgreSQL Transaction
- Ownership Verification
- LDAP Roles (Customer/Admin)
- 401 & 403 Handling

### Week 2 – Notifications & Testing
- Kafka Integration
- Notification Service
- Sender & Receiver Notifications
- Notification API
- Notification Recovery
- Rush Test (50 Concurrent Transfers)
- JUnit Tests
- Robot Framework (8+ API Tests)

### Final Submission
- README.md
- JOURNAL.md
- docker-compose.yml
- ldap/users.ldif
- db/schema.sql
- scripts/rush.sh
- Git commits

## Day 1 – Assignment Review and Project Setup

### Objective
Understand the Gullak Wallet assignment and prepare the development environment and project structure.

### Work Completed
- Reviewed the intern assignment document and understood the application requirements.
- Identified the required technologies: Java 21, Quarkus, PostgreSQL, Kafka, OpenLDAP, Docker Compose, Maven, and Robot Framework.
- Created the project directory structure for wallet-api, notification-service, database, LDAP, scripts, and tests.
- Prepared Docker Compose configuration for PostgreSQL, Kafka, and OpenLDAP.
- Started the infrastructure services using Docker Compose.
- Configured PostgreSQL using port 5433 on the host to avoid conflict with the local PostgreSQL service.
- Configured OpenLDAP with the domain `gullak.bank`.
- Created the LDAP organizational units `People` and `Groups` using an LDIF file.
- Successfully added both organizational units to the LDAP directory using `ldapadd`.
- RegisterRequest and RegisterResponse DTO classes were created for the registration API.
- Added fields: fullName, username, password, and email, along with getter and setter methods.
- Created AuthResource for mapping the registration API endpoint.

### Verification
- Verified the Docker containers were running.
- Confirmed the LDAP base DN: `dc=gullak,dc=bank`.
- Confirmed that the `People` and `Groups` organizational units were successfully created.

### Next Step
- Configure and implement user registration through wallet-api.
- Integrate wallet-api with LDAP for dynamic user creation.
- Implement authentication and role-based authorization.


## Day 2 – LDAP Registration Implementation & Verification (24 Nov 2026)

### Work Completed
- Created LDAP organizational units: `ou=People` and `ou=Groups`.
- Created LDAP groups: `customer` and `admin`.
- Tested the user registration API.
- Verified that the registered user `anand01` exists in LDAP under `ou=People`.
- Verified the user's name, username and email attributes.
- Confirmed that `anand01` is a member of the `customer` group using `ldapsearch`.

### Issues Faced
- LDAP registration initially failed because `ou=People` and `ou=Groups` were missing.
- LDAP import initially failed due to credential issues during binding.
- Corrected the LDAP import command and successfully created the required LDAP entries.

### Verification
- LDAP user search returned `result: 0 Success`.
- LDAP customer group search returned `result: 0 Success`.
- User entry and customer group membership were both confirmed.

### Next Step
- Plan login scenarios and request/response structure.
- Implement LDAP-based login authentication and validation.


## Day 3 – Daily Work Journal

### Work Completed
1. Implemented the login functionality using LDAP authentication.
2. Integrated manually generated JWT tokens using HMAC-SHA256 (HS256).
3. Added JWT claims such as issuer (`iss`), subject (`sub`), issued-at (`iat`), and expiration (`exp`).
4. Configured the JWT secret using an environment variable.
5. Implemented a custom JWT token validator for signature and claim verification.
6. Created a protected `/secure/test` endpoint to test JWT authentication.
7. Tested the login and protected endpoint using Postman.

### Issue Faced
While testing the protected endpoint through Postman, the `/secure/test` endpoint continued returning `401 Unauthorized` even when a JWT token was provided. Requests without a token were also rejected. Although the custom JWT filter was triggered, authentication with a valid token could not be verified.

### Next Step
- Troubleshoot and resolve the JWT validation and authentication issue.
- Verify successful access to protected endpoints using a valid token.
- Test missing, invalid, expired, and valid JWT tokens.


## Day 4 Daily Work Journal

### Work Done
- Worked on login and registration functionality and defined account ownership based on the authenticated user's identity.
- Configured LDAP users and roles, including the Admin user, and verified role-based authentication.
- Implemented the Account module, including account creation and fetching account details by account ID.
- Verified account access for the account owner, Admin, and other users to ensure proper authorization.
- Configured PostgreSQL connection with the application and verified account persistence in the correct database.
- Started the Transfer module by preparing the request DTO, entity, and repository according to the required database schema.
- Reviewed the transfer workflow, validations, transaction handling, duplicate request prevention, and failed transfer record maintenance.

### Challenges Faced
- Identified that account data was being persisted somewhere, but not in the intended PostgreSQL database due to missing datasource configuration.
- Understood how PanacheRepository provides built-in database methods without requiring custom repository implementations.
- Clarified how to handle duplicate transfer requests and maintain transaction consistency without relying on users to manually provide a request ID.

### Next Step
- Implement `TransferService` and `TransferResource`.
- Handle successful and failed transfers with proper transaction and audit management.
- Test transfer scenarios using Postman.


## Day 5 Daily Work

### Work Done

- Implemented transfer logic in `TransferService`, including sender debit and receiver credit.
- Added validation for account existence, ownership, same-account transfers, and insufficient balance.
- Implemented account locking using `findByIdForUpdate()` to prevent concurrent transfer issues.
- Created and saved successful transfer records with request ID, amount, status, and timestamps.
- Reviewed `@Transactional`, transaction commit, and rollback behavior, including how failed transactions revert database changes.
- Discussed how failed transfer attempts can be recorded separately for audit/history without being lost during rollback.

### Next Step:
- Test transfer success and failure scenarios, verify database balance changes and transaction rollback, and implement failed transfer audit logging.


## Daily 6 Daily Work

### Work Completed

- Implemented the transfer audit functionality to maintain a history of both successful and failed transfer attempts.
- Updated the `transfer_audit` table to include `transfer_id` for linking successful audit records with their corresponding transactions.
- Modified `TransferAuditService` to handle successful and failed transfer audit records separately.
- Integrated successful transfer auditing into `TransferService`. The successful transfer and its audit record are saved within the same transaction to maintain data consistency.
- Integrated failure auditing into `TransferResource` so failed transfer attempts are recorded independently, even when the main transaction is rolled back.
- Updated the `Transfer` entity to remove obsolete fields related to failure reasons, reversals, and `updated_at`.
- Built the application successfully and verified that the audit integration was working correctly.

### Verification

- Verified that successful transfers are stored in both `transfer` and `transfer_audit` tables.
- Verified that the successful audit record contains the correct `transfer_id`.
- Tested an insufficient balance scenario and confirmed that the failed transfer is recorded in `transfer_audit` with the failure reason `Insufficient balance`.
- Confirmed that failed transfers do not create financial transaction records in the `transfer` table.

### Next Step

- Redesign the account module based on Anurag Sir feedback.
- Introduce a unique 16-digit account number.
- Restrict each user to one account and return an appropriate message if they attempt to create another.
- Replace `owner_uid` with `owner_username` for account ownership identification.
- Update account creation, ownership validation, and balance update logic accordingly.

## Day 7 Daily Work

### Work Completed

### 29 November 2026

- Updated account implementation according to Anurag Sir's feedback.
- Added unique 16-digit account number generation and updated account APIs to use account numbers.
- Replaced `owner_uid` with `owner_username` for account ownership verification.
- Updated transfer functionality to use account numbers instead of internal account IDs.
- Implemented login authentication and authorization checks for transfer requests.
- Verified transfer validations, error codes, rollback and failure scenarios.
- Set up phpLDAPadmin UI using Docker Compose and connected it to the existing OpenLDAP container.
- Explored LDAP directory structure, users, groups and attributes through the UI.

### Next Plan:
- Kafka UI setup and Kafka integration.

# Week 1 — Core Wallet Development

## Assignment Requirements
- [x] Quarkus 3.15 project setup with Java 21 and Maven.
- [x] PostgreSQL database configuration and schema creation.
- [x] LDAP authentication with customer/admin groups.
- [x] JWT authentication and role-based authorization.
- [x] `POST /accounts` – Account creation.
- [x] `GET /accounts/{id}` – Account details.
- [x] `POST /transfers` – Money transfer with atomic debit and credit.
- [x] Account statement API.
- [x] Account ownership and access control.
- [x] Input validation and error handling.
- [x] API testing, including error codes and security scenarios.

## Additional Features
- [x] Unique 16-digit account numbers.
- [x] Database row locking for concurrent transfers.
- [x] `transfer_audit` table for successful and failed attempts.
- [x] Failure reason tracking.
- [x] Account statement includes sent, received, and failed transfer records.

## Status
- [x] Week 1 core implementation and testing completed.

**Next:** Week 2 — Kafka integration and notification service.

### Week 2 - Notification-Service

## 02 December 2026

### Today's Work

**Wallet API:**
1. Created `TransferEventProducer` to publish transfer events to Kafka.
2. Integrated the producer with `TransferService`.
3. Configured Kafka producer for the `transfers` topic.
4. Added logic to publish events only after successful database commit.

**Notification Service:**
1. Developed the `notification-service` module.
2. Created the Notification entity and repository.
3. Implemented Kafka consumer to receive transfer events.
4. Added logic to save sender and receiver notifications in PostgreSQL.
5. Implemented the GET `/notifications` API to fetch user-specific notifications.
6. Configured Kafka consumer and JWT verification.
7. Successfully built and started the notification-service.

### Next Work
1. Test transfer event publishing from wallet-api.
2. Verify event consumption by notification-service.
3. Verify sender and receiver notifications in PostgreSQL.
4. Test notification delivery when notification-service is unavailable.


### 03 December 2026 – Gullak Wallet Development
### Today's Work

**1. Notification Service**
- Worked on the notification event processing and database persistence issue.
- Fixed the issue where notification events were not being stored in the database.
- Updated the notification database table structure to support notification records correctly.
- Verified notification event processing and database storage.

**2. Rush Test Preparation**
- Created and updated `rush.sh` to execute 50 concurrent money transfer requests of ₹100 each.
- Updated the request payload to use sender and receiver account numbers instead of account IDs.
- Verified script syntax using `bash -n rush.sh`.
- Executed a single transfer API request before starting the concurrent test.
- Received HTTP 403 Forbidden and started investigating authorization and account ownership validation.
- Decoded the JWT and verified the username, customer role, issuer, and expiry.

**Next Steps**
- Investigate and resolve the HTTP 403 error.
- Run the 50-request concurrent transfer test.
- Verify final account balance and transaction results.


##Today's Work

###04 December 2026

### Work Completed

1. Updated Account Statement implementation, including response DTO, service logic, and transfer repository.

2. Updated Notification Service Maven configuration and removed the old `data.sql` file.

3. Worked on the `rush.sh` script for concurrent transfer testing.

4. Monitored Kafka consumer logs and verified transfer event processing through the `transfers` topic.

5. Practiced PostgreSQL queries to verify transfer and notification records.
