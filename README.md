# Gullak Wallet

A microservices-based digital wallet application developed as part of the Gullak Wallet Internship Assignment.

The application provides secure authentication, account management, money transfers, transaction auditing, and asynchronous notifications using Quarkus, PostgreSQL, Apache Kafka, and OpenLDAP.

## Table of Contents

1. Project Overview
2. Technology Stack
3. Architecture
4. Project Structure
5. Prerequisites
6. Environment Configuration
7. Setup and Installation
8. Running the Application
9. API Documentation
10. Testing
11. Design Decisions
12. Shutdown
13. Security

## 1. Project Overview

Gullak Wallet consists of two independent Quarkus microservices:

- **wallet-api:** Handles authentication, accounts, balances, transfers, statements, and transfer events.
- **notification-service:** Consumes transfer events from Kafka and creates notifications for both sender and receiver.

The infrastructure components run using Docker Compose, while both Quarkus services can run locally using Maven.

## 2. Technology Stack

| Technology | Version |
|---|---|
| Java | 21 |
| Quarkus | 3.40.1.2 |
| Maven | 3.9+ |
| PostgreSQL | 17 |
| Apache Kafka | 4.0.0 |
| OpenLDAP | 1.5.0 |
| Docker Compose | v2 |
| JUnit | 5 |
| Robot Framework | 7.x |

## 3. Architecture

The application follows an event-driven microservices architecture.

### Services

**Wallet API (Port 8085)**

- User authentication and authorization
- Account management
- Balance management
- Money transfers
- Account statements
- Transaction auditing
- Publishing successful transfer events to Kafka

**Notification Service (Port 8088)**

- Consumes transfer events from Kafka
- Processes sender and receiver notifications
- Stores notification records in PostgreSQL
- Provides notification APIs

### Infrastructure

| Component | Port | Purpose |
|---|---:|---|
| PostgreSQL | 5433 | Application database |
| Kafka | 9092 | Event messaging |
| OpenLDAP | 389 | Authentication and roles |
| Kafka UI | 8087 | Kafka monitoring |
| phpLDAPadmin | 8086 | LDAP management |

### Transfer Workflow

1. An authenticated user initiates a transfer.
2. Wallet API validates the request and account ownership.
3. Sender and receiver account records are locked.
4. Balance validation is performed.
5. Debit, credit, transfer, and audit operations are handled transactionally.
6. The transaction is committed.
7. Wallet API publishes a transfer event to Kafka.
8. Notification Service consumes the event.
9. Notifications are created for both sender and receiver.
10. Users can retrieve their notifications through the notification API.

## 4. Project Structure

```text
gullak-wallet/
│
├── wallet-api/
│   ├── src/
│   ├── pom.xml
│   └── keys/
│
├── notification-service/
│   ├── src/
│   ├── pom.xml
│   └── keys/
│
├── db/
│   └── schema.sql
│
├── ldap/
│   ├── users.ldif
│
├── scripts/
│   └── rush.sh
│
├── tests/
│   └── robot/
│
├── docker-compose.yml
├── .env.example
├── .gitignore
├── JOURNAL.md
└── README.md
```

## 5. Prerequisites

Install the following software before starting:

- Java Development Kit 21
- Apache Maven 3.9 or later
- Docker Engine
- Docker Compose v2
- Git

Verify installations:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## 6. Environment Configuration

Clone the repository:

```bash
git clone <repository-url>
cd gullak-wallet
```

Create the environment configuration:

```bash
cp .env.example .env
```

Configure the following variables in `.env`:

```env
POSTGRES_PASSWORD=your_postgres_password
LDAP_ADMIN_PASSWORD=your_ldap_admin_password
```

The same credentials must be used by the Docker infrastructure and Quarkus applications.

**Important:** Never commit `.env` or private JWT signing keys to Git.

## 7. Setup and Installation

### Step 1: Start Infrastructure

Start PostgreSQL, Kafka, OpenLDAP, Kafka UI, and phpLDAPadmin:

```bash
docker compose up -d
```

Verify containers:

```bash
docker compose ps
```

Check PostgreSQL readiness:

```bash
docker exec gullak-postgres \
  pg_isready -U gullak_admin -d gullak
```

### Step 2: Initialize Database

Initialize the database schema:

```bash
docker exec -i gullak-postgres \
  psql -U gullak_admin -d gullak < db/schema.sql
```

This command is intended for a fresh database.

Verify database tables:

```bash
docker exec -it gullak-postgres \
  psql -U gullak_admin -d gullak
```

Inside PostgreSQL:

```sql
\dt
```

Expected tables:

- account
- transfer
- transfer_audit
- notification

### Step 3: Initialize OpenLDAP

The LDAP initialization file is located at:

```text
ldap/users.ldif
```

Load the initial LDAP entries:

```bash
set -a
source .env
set +a

ldapadd -x \
  -H ldap://localhost:389 \
  -D "cn=admin,dc=gullak,dc=bank" \
  -w "$LDAP_ADMIN_PASSWORD" \
  -f ldap/users.ldif
```

Verify LDAP entries:

```bash
ldapsearch -x \
  -H ldap://localhost:389 \
  -b "dc=gullak,dc=bank" \
  "(objectClass=*)"
```

LDAP users and group membership are managed through OpenLDAP.

### Step 4: Start Wallet API

Open a terminal from the project root:

```bash
set -a
source .env
set +a

cd wallet-api
mvn quarkus:dev
```

Wallet API starts on:

```text
http://localhost:8085
```

### Step 5: Start Notification Service

Open another terminal from the project root:

```bash
set -a
source .env
set +a

cd notification-service
mvn quarkus:dev
```

Notification Service starts on:

```text
http://localhost:8088
```

Both services connect to the same PostgreSQL database and Kafka broker.

## 8. API Documentation

Swagger UI is available in Quarkus development mode.

| Service | Swagger UI |
|---|---|
| Wallet API | http://localhost:8085/q/swagger-ui |
| Notification Service | http://localhost:8088/q/swagger-ui |

### Main API Operations

**Wallet API**

| Method | Endpoint | Description |
|---|---|---|
| POST | /register | User registration, if exposed by the application |
| POST | /login | User authentication |
| POST | /accounts | Create account |
| GET | /accounts/{id} | Retrieve account |
| POST | /transfers | Transfer money |
| GET | /accounts/{id}/statement | Account statement |

**Notification Service**

| Method | Endpoint | Description |
|---|---|---|
| GET | /notifications | Retrieve notifications for authenticated user |

Refer to Swagger UI for the actual request formats, response structures, and security requirements.

## 9. Testing

### Build Wallet API

```bash
cd wallet-api
mvn clean package
```

### Build Notification Service

```bash
cd notification-service
mvn clean package
```

### Run Unit Tests

Run in each service directory:

```bash
mvn test
```

### Concurrent Transfer Test

The project includes a rush test script:

```bash
cd scripts
./rush.sh
```

The assignment specifies 50 concurrent transfers of ₹100 from an account initially holding ₹2,000.

Expected result:

- 20 successful transfers.
- 30 rejected transfers due to insufficient balance.
- Final account balance: ₹0.
- Account balance must never become negative.

### Robot Framework Tests

Robot Framework API tests are maintained under:

```text
tests/robot/
```

These tests cover API functionality, authentication, authorization, transfer validation, and notifications.

## 10. Design Decisions

### Why Kafka?

Kafka provides asynchronous communication between wallet-api and notification-service.

The Wallet API does not depend on the availability of the Notification Service to complete a successful transfer.

If the Notification Service is temporarily unavailable, Kafka retains the transfer events for later consumption.

This provides loose coupling and improves service reliability.

### Why OpenLDAP?

OpenLDAP provides centralized identity and access management.

- Stores user credentials and group membership.
- Supports customer and admin roles.
- Integrates with Quarkus LDAP security.
- Allows role-based authorization using `@RolesAllowed`.

### How Are Transfers Kept Safe?

The application uses several mechanisms to protect financial transactions:

- Database transactions for atomic debit and credit operations.
- Row-level locking to prevent concurrent balance updates.
- Balance validation before completing transfers.
- Database CHECK constraints to prevent negative balances.
- Unique request IDs for transfer idempotency.
- Transfer audit records for successful and failed operations.

Money is stored in paise using `BIGINT`, avoiding floating-point precision issues.

## 11. Shutdown

Stop both Quarkus services using `Ctrl + C` in their respective terminals.

Stop Docker infrastructure:

```bash
docker compose down
```

To remove persistent Docker volumes as well:

```bash
docker compose down -v
```

**Warning:** The second command deletes persisted PostgreSQL and LDAP data. Use it only when you intentionally want a complete reset.

## 12. Security

- LDAP-based authentication.
- Role-based access control.
- JWT-based authentication between API requests and services.
- Environment-based database and LDAP credentials.
- Private JWT signing key maintained separately from public configuration.
- No production or client data is used.

---

## Author

**Anand Kumar**

Backend Development Intern

**Project:** Gullak Wallet Internship Assignment

