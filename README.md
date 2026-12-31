# Care Microservice

Care is a Java/Spring Boot microservice for processing telecommunications orders, managing product approvals, notifying customer care agents, and forwarding approved orders to the Ordering Fulfilment service.

## Features

- Asynchronous order intake through RabbitMQ.
- Persistence of clients, orders and products in MariaDB.
- Automatic and manual product approval.
- Paginated order retrieval through a REST API.
- Stateless JWT authentication.
- HTML order confirmation emails to a configured care agent.
- Database migrations using Liquibase.
- Interactive API documentation using Swagger UI.
- Integration testing using Testcontainers.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Programming language |
| Spring Boot 4.1.0 | Application framework (version declared in POM) |
| Maven | Build and dependency management |
| Spring Web MVC / RestClient | REST API and outbound HTTP integration |
| Spring Data JPA / Hibernate | Persistence |
| MariaDB | Relational database |
| Liquibase | Database migrations |
| RabbitMQ / Spring AMQP | Asynchronous messaging |
| Spring Security / JWT (HS256) | Authentication |
| Spring Mail | SMTP email notifications |
| Springdoc OpenAPI 2.8.14 | API documentation |
| Lombok | Boilerplate reduction |
| JUnit / Testcontainers | Testing |

## Architecture

```mermaid
flowchart LR
    A[Order Taking service] -->|Order message| B[RabbitMQ]
    B --> C[Care microservice]
    C --> D[(MariaDB)]
    C -->|Confirmation email| E[SMTP / Care agent]
    F[Authenticated care user] -->|List or approve orders| C
    C -->|Approved order via REST| G[Ordering Fulfilment service]
```

### Order processing workflow

1. `OrderTakingConsumer` receives an `OrderDto` from RabbitMQ.
2. `CareService` saves the client, order and associated products.
3. Products matching `app.productsNotApproved` receive the `Pending` status. Other products receive `Approved`.
4. If no products are pending, the order is immediately forwarded to Ordering Fulfilment.
5. The consumer attempts to send an HTML confirmation email to the configured care agent. Email failures are logged.
6. An authenticated user can manually approve an order. All its products become `Approved`, and the order is forwarded to fulfilment.

By default, `Mobile` requires manual approval. The other product types are automatically approved.

## Getting started

### Prerequisites

- JDK 21
- Apache Maven
- MariaDB (port 3306)
- RabbitMQ (port 5672)
- Local SMTP server, such as Mailpit (port 1025)
- Ordering Fulfilment service (port 8087), for forwarding approved orders
- Docker, if running integration tests or the optional local infrastructure below

### 1. Start local infrastructure

If the dependencies are not already running, the following Docker compose on ordertaking project:

### 2. Configure the application

Configuration is located in `src/main/resources/application.properties`.

| Property | Development default / purpose |
| --- | --- |
| `server.port` | `8086` |
| `spring.profiles.active` | `dev` |
| `spring.liquibase.contexts` | `dev` |
| `spring.datasource.url` | MariaDB at `localhost:3306/care` |
| `spring.datasource.username` | `root` |
| `spring.datasource.password` | Local database password |
| `spring.jpa.hibernate.ddl-auto` | `none` (Liquibase manages schema) |
| `spring.rabbitmq.host` | `localhost` |
| `spring.rabbitmq.port` | `5672` |
| `spring.rabbitmq.username` / `password` | `guest` / `guest` (local only) |
| `spring.mail.host` | `localhost` |
| `spring.mail.port` | `1025` |
| `app.email.agent` | Recipient of order confirmation emails |
| `app.productsNotApproved` | `Mobile` |
| `app.ordering.url` | `http://localhost:8087` |
| `security.jwt.secret` | Base64-encoded signing key, at least 32 decoded bytes |
| `logging.file.name` | `logs/care.log` |

Generate a fresh signing secret before running locally (requires OpenSSL):

```bash
export SECURITY_JWT_SECRET="$(openssl rand -base64 32)"
```

The existing Liquibase changelogs require MariaDB and a database user named `root`. Review those preconditions before switching to a least-privilege migration account.

### 3. Build and run

From the `care` directory containing `pom.xml`:

```bash
mvn clean package
mvn spring-boot:run
```

Alternatively, run the packaged application:

```bash
java -jar target/care-0.0.1-SNAPSHOT.jar
```

The default base URL is `http://localhost:8086`.

## REST API

| Method | Endpoint | Authentication | Description |
| --- | --- | --- | --- |
| POST | `/login` | Public | Authenticate and obtain a JWT |
| GET | `/api/care/orders?page=0&size=10` | Bearer JWT | Retrieve paginated orders |
| POST | `/api/care/approve/{orderId}` | Bearer JWT | Approve all products in an order and forward it |

### Authenticate

The current implementation uses an in-memory development user defined in `SecurityConfig.java`. Use that local account for testing; replace it before deploying.

```bash
curl -X POST http://localhost:8086/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"<username>","password":"<password>"}'
```

Response:

```json
{"token":"<jwt-token>"}
```

Tokens expire after 900 seconds (15 minutes). Set the returned token in your shell:

```bash
export TOKEN='<jwt-token>'
```

### Retrieve orders

```bash
curl 'http://localhost:8086/api/care/orders?page=0&size=10' \
  -H "Authorization: Bearer $TOKEN"
```

The endpoint returns a Spring Data `Page<OrderDto>`. Pagination is zero-based; the defaults are page `0` and size `10`.

### Approve an order

```bash
curl -X POST 'http://localhost:8086/api/care/approve/<order-uuid>' \
  -H "Authorization: Bearer $TOKEN"
```

Successful response (`200 OK`):

```text
Order sent to ordering fulfilment
```

An unknown order ID produces `400 Bad Request` with the business exception message.

### API documentation

- [Swagger UI](http://localhost:8086/swagger-ui.html)
- [OpenAPI JSON](http://localhost:8086/v3/api-docs)

Both documentation routes are publicly accessible in the current security configuration.

## RabbitMQ integration

| Setting | Value |
| --- | --- |
| Exchange | `orders.taking.exchange` |
| Exchange type | Direct |
| Queue | `orders.taking.queue` (durable) |
| Routing key | `orders.taking.routing.key` |
| Message format | JSON (`OrderDto`) |
| Acknowledgement | Automatic |
| Consumer concurrency | 2–5 |
| Prefetch | 10 |
| Retry attempts | 3 (configured maximum) |
| Initial retry interval | 1000 ms |
| Retry multiplier | 2 |
| Requeue rejected messages | Disabled |

Publish an order message to the exchange using the routing key above. Example payload:

```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "createdOn": "2026-12-30 10:00:00",
  "client": {
    "clientId": "550e8400-e29b-41d4-a716-446655440001",
    "firstName": "Jane",
    "lastName": "Doe",
    "phoneNumber": "+351910000000",
    "email": "jane@example.com",
    "installationAddress": "Example Street, Lisbon",
    "installationDate": "2027-01-05T10:00:00"
  },
  "products": [
    {"productName": "Internet", "packageName": "Internet_1Gbps"},
    {"productName": "Mobile", "packageName": "Mobile_Postpaid"}
  ]
}
```

With the default approval rule, this order remains awaiting manual approval because it contains a Mobile product. Product statuses are assigned by Care.

## Supported products

| Product | Package enum values |
| --- | --- |
| Internet | `Internet_250Mbps`, `Internet_1Gbps` |
| TV | `TV_90_Channels`, `TV_140_Channels` |
| Telephony | `Telephony_Free_On_net_Calls`, `Telephony_Unlimited_Calls` |
| Mobile | `Mobile_Prepaid`, `Mobile_Postpaid` |

Product status values: `Pending`, `Approved`.

## Ordering Fulfilment integration

Approved orders are sent as JSON using `RestClient`:

```http
POST http://localhost:8087/api/ordering/create
Content-Type: application/json
```

The base URL is configurable through `app.ordering.url`. The outbound call is skipped when the `test` profile is active.

## Database

Liquibase changelogs are stored under `src/main/resources/db/changelog/`.

| Table | Contents |
| --- | --- |
| `client` | Client identity, contact and installation details |
| `orders` | Order UUID, client reference and creation date |
| `product` | Product ID, order reference, product name, package and status |

The master changelog includes migrations `1.0.0`, `1.0.1` and `1.0.2`.

## Email notifications

The service sends HTML order confirmations from `no-reply@company.com` to the address configured in `app.email.agent`. Emails contain order details, customer and installation information, and product approval statuses. With the optional Mailpit container, view local messages at <http://localhost:8025>.

## Project structure

```text
care/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/care/
│   │   │   ├── CareApplication.java
│   │   │   ├── config/       # Security, RabbitMQ, OpenAPI, REST client
│   │   │   ├── controller/   # REST endpoints and exception handling
│   │   │   ├── dto/          # DTOs and enums
│   │   │   ├── entity/       # JPA entities
│   │   │   ├── messaging/    # RabbitMQ consumer
│   │   │   ├── repository/   # Data access
│   │   │   └── service/      # Business logic, JWT and email
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/changelog/
│   └── test/
│       ├── java/com/care/    # Application, controller, service and consumer tests
│       └── resources/application.properties
├── logs/                     # Generated application logs
└── target/                   # Generated build output
```

## Testing

Ensure Docker is running, then execute:

```bash
mvn clean test
```

Integration test configuration uses MariaDB `11.4` and RabbitMQ `3.13-management` containers. The test profile disables automatic RabbitMQ listener startup and skips outbound fulfilment calls. Test classes include `CareApplicationTests`, `CareControllerTest`, `CareServiceTest` and `OrderTakingConsumerTest`.

## Security and production considerations

- Replace the hardcoded in-memory user and development credentials; rotate the JWT signing secret supplied in the source archive.
- Use environment variables or a secrets manager rather than committing secrets.
- Use TLS, restricted database permissions and authenticated SMTP in production.
- Review access to Swagger UI and OpenAPI endpoints.
- Review idempotency and transaction boundaries: repeated approval or message retries may cause repeated fulfilment requests. No explicit dead-letter queue is configured in the inspected RabbitMQ configuration.
- Avoid publishing logs, IDE metadata, build output or sensitive customer information to source control.

## License

No license was identified in the supplied project archive. Add an appropriate license before distributing the project.

---

Documentation is based on the supplied source and configuration. The setup commands and API examples have not been executed or integration-tested as part of README generation.
