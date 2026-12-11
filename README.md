# Enterprise Digital Banking

A runnable banking simulation with exactly 12 independently executable Spring
Boot applications. The root Maven POM builds the reactor. The shared Java
sources are compiled into each application and do not start another process.

## Local prerequisites

- JDK 17 or 21. The build targets Java 17.
- Maven 3.9, PostgreSQL 16 or later, and a local Kafka 3.8-compatible broker.
- OpenSSL to generate RSA keys, psql to provision databases, and optional
  Python 3 for the end-to-end test.
- Run commands from this project's root. The shell examples use Bash or WSL.

## Architecture

| Application | Port | Database | Responsibility |
|---|---:|---|---|
| API Gateway | 8080 | api_gateway | Explicit customer-facing routes, route inventory, Eureka registry, Config Server |
| Customer | 8081 | customer_service | Create and update customer profiles |
| Authentication | 8082 | authentication_service | Register users, hash passwords, issue signed access tokens |
| Account | 8083 | account_service | Open accounts, enforce account ownership, share account metadata with authorized services |
| Transaction | 8084 | transaction_service | Authoritative balances, double-entry ledger, deposits, withdrawals, financial idempotency and outbox |
| Fund Transfer | 8085 | fund_transfer_service | Save and track transfer workflows and reconcile by idempotency key |
| Payment | 8086 | payment_service | Simulated payment workflow with a clearing-account posting |
| Loan | 8087 | loan_service | Submit loan applications and record an operator decision |
| Card Management | 8088 | card_management_service | Create simulated cards and freeze or activate them |
| Beneficiary | 8089 | beneficiary_service | Create and list payees after confirming the target account exists |
| Notification | 8090 | notification_service | Build an in-app activity feed from ledger events |
| Statement | 8091 | statement_service | Present account transaction history from Kafka events |

Gateway routing and OpenFeign resolve service names through Eureka. The gateway
also serves centralized shared properties through Spring Cloud Config.
Authentication signs JWTs with an RSA private key. All services validate the
signature, issuer, audience, and expiry with the public key. The ledger uses the
original user token for ownership checks and a separate internal header for
service-only requests. The gateway publishes selected API paths. Its registry
and config endpoints require separate HTTP Basic credentials.

Each application owns its database. References to another service's records are
UUIDs. A ledger transaction updates both balances, records equal and opposite
journal lines, and writes the outbox event together. An idempotency lock and
unique key prevent concurrent duplicate postings. Transfer and Payment record
their workflow before calling Transaction. If a response is lost, retry the
same request using the same key. The existing ledger result can then be linked
to the workflow. Kafka consumers deduplicate events by event UUID.

## Request and event paths

```mermaid
flowchart TD
    U["API client"] --> G["API Gateway"]
    G --> T["Fund Transfer or Payment"]
    T --> L["Transaction ledger"]
    L --> A["Account ownership"]
    L --> K["Kafka outbox publication"]
    K --> S["Statement"]
    K --> N["Notification"]
```

The service name route and discovery state are separate. If a gateway route
returns 503 immediately after startup, confirm its target service is healthy,
then allow the registry to refresh. For a missing statement, verify the
financial API returned a posting ID, then check the Transaction outbox and
the consumer logs. Retry monetary operations using their original keys.

## 1. Create local credentials and keys

Use a dedicated local PostgreSQL instance and Kafka broker. Start both with
their own installation tools. The examples expect PostgreSQL at
`127.0.0.1:5432` and Kafka at `127.0.0.1:9092`.

```bash
umask 077
mkdir -p keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
openssl pkey -in keys/private.pem -pubout -out keys/public.pem

export BANK_DB_PASSWORD="$(openssl rand -hex 24)"
export BANK_CONFIG_USER=bank-config
export BANK_CONFIG_PASSWORD="$(openssl rand -hex 24)"
export BANK_INTERNAL_TOKEN="$(openssl rand -hex 32)"
export BANK_ADMIN_PASSWORD="$(openssl rand -hex 24)"
export BANK_EUREKA_URL="http://${BANK_CONFIG_USER}:${BANK_CONFIG_PASSWORD}@localhost:8080/eureka/"
export BANK_KAFKA=localhost:9092
```

Run these once for a fresh local installation. Keep the values available for
future starts. Generating new values does not rotate existing PostgreSQL or
application passwords. Start only Authentication with access to the RSA private
key. The other applications read the public key. Paths can be overridden with
`BANK_PUBLIC_KEY` and `BANK_PRIVATE_KEY`.

## 2. Initialize PostgreSQL

Run this once as a PostgreSQL administrator against a fresh instance:

```bash
psql -h localhost -U postgres -d postgres -f database/init.sql
```

The script creates the databases, one role per database, and revokes public
connection access. It reads the initial local password from the environment.
For an isolated setup, assign distinct database passwords to each role and
supply the corresponding `BANK_DB_PASSWORD` to each process. Flyway creates
tables as the owning service starts. `BANK_DB_BASE` overrides the JDBC URL
prefix, including the final slash.

## 3. Build and start the services

```bash
java -version
mvn -version
mvn clean verify
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

Wait for gateway health in a second terminal:

```bash
curl -fsS http://localhost:8080/actuator/health
```

In terminals with the same environment, start each remaining JAR from the
project root. Start Authentication and Account before trying business requests.
Config and discovery run on the gateway. Eureka registration and lookup can
take several seconds after health starts returning UP.

```bash
java -jar authentication-service/target/authentication-service-1.0.0.jar
java -jar customer-service/target/customer-service-1.0.0.jar
java -jar account-service/target/account-service-1.0.0.jar
java -jar transaction-service/target/transaction-service-1.0.0.jar
java -jar fund-transfer-service/target/fund-transfer-service-1.0.0.jar
java -jar payment-service/target/payment-service-1.0.0.jar
java -jar loan-service/target/loan-service-1.0.0.jar
java -jar card-management-service/target/card-management-service-1.0.0.jar
java -jar beneficiary-service/target/beneficiary-service-1.0.0.jar
java -jar notification-service/target/notification-service-1.0.0.jar
java -jar statement-service/target/statement-service-1.0.0.jar
```

At the first Authentication startup, `BANK_ADMIN_PASSWORD` provisions the
`bank-admin` operator if it does not exist. Existing credentials remain valid
across restarts. For local inspection, each app exposes `/actuator/health`,
`/actuator/health/liveness` and `/actuator/health/readiness` on its own port.
The default Actuator readiness group reports the application's readiness state.
Use an end-to-end application check for Kafka delivery and downstream calls.

## 4. Seed fictional data and verify the whole application

```bash
python3 tests/smoke.py
```

The test uses synthetic users, deposits, loans, cards, a beneficiary, a payment
and a transfer. It verifies authorization failures, a concurrent duplicate
transfer, end balances, and Kafka-fed statements and notifications. It creates
fictional records in your local databases. You can rerun it with new customers.
For manual requests, see [API examples](examples/API.md) and import
[the Postman collection](examples/Banking.postman_collection.json).

## Verification of this release

The Maven reactor built all 12 modules and passed 14 JUnit tests using
JDK 21 with Java 17 target bytecode. The end-to-end test ran all 12
applications against PostgreSQL 16.6 and Kafka 3.8.1. It verified gateway
routing, JWT access, Feign calls, concurrent transfer idempotency, final
balances, and Kafka-backed statement and notification records.

## Local configuration reference

| Variable | Used for |
|---|---|
| BANK_DB_BASE, BANK_DB_PASSWORD | JDBC URL prefix and the service's database password |
| BANK_CONFIG_URL, BANK_CONFIG_USER, BANK_CONFIG_PASSWORD | Config Server endpoint and authentication |
| BANK_EUREKA_URL | Eureka endpoint with local Basic credentials |
| BANK_BIND, BANK_HOST, SERVER_PORT | Listen address, advertised hostname, port |
| BANK_PUBLIC_KEY, BANK_PRIVATE_KEY, BANK_ISSUER | JWT key locations and issuer |
| BANK_INTERNAL_TOKEN | Internal service request authentication, at least 32 characters |
| BANK_ADMIN_PASSWORD | Optional first-run operator password |
| BANK_KAFKA, BANK_OUTBOX_POLL_MS | Kafka broker addresses and publish polling interval |

## Scope and operation

This is an enterprise-style local simulation. Deposits are operator-only and
payments post to a simulated clearing account. Cards contain only simulated
last-four values and have no payment-network integration. Loan approval records
a decision and does not disburse funds. Notifications are in-app records.

The baseline deliberately uses a single broker with replication factor one, a
single gateway hosting discovery and config, and a shared lab credential for
internal calls. A production environment needs separately scoped workload
identities, TLS, key rotation, rate controls, stronger audit and compliance
controls, highly available infrastructure, and a regulated payment provider.
The service layer encapsulates those boundaries for later integration.

To stop local application processes, use Ctrl+C in their terminals. PostgreSQL
and Kafka retain local state. The checked-in database script is for
initialization. Use a disposable local instance for a clean repeatable lab.
## Gateway health check

After starting the API Gateway, run `curl -fsS http://127.0.0.1:8080/actuator/health` from the Ubuntu terminal. A healthy Gateway returns `"status":"UP"`.