# 📘 Design Decisions & Trade-offs

## 🧩 Design Choices & Rationale

### ✅ Functional Requirements

The application simulates a financial **wallet system**, where users can:

- Create accounts and wallets
- Deposit and withdraw money
- Transfer funds between wallets
- Retrieve balances and transaction history within a time period

**Design decisions:**

1. **RESTful API with Spring Boot**  
   Chosen for fast development, testability, and maturity within the Java ecosystem.

2. **User & Wallet Model Separation**  
   Clean domain design with a one-to-one relationship (`User ↔ Wallet`), ensuring extensibility.

3. **Service Layer (WalletService)**  
   Business logic is abstracted from the controller, improving testability and maintainability.

4. **Spring Security (Basic Auth)**  
   All endpoints are protected. Only authenticated users can perform sensitive actions like deposit/withdraw.

5. **H2 In-Memory Database**  
   Quick setup for development and testing, zero external dependencies.

6. **Swagger UI & Spring Actuator**  
   Swagger provides API documentation and testing; Actuator enables basic observability and system health monitoring.

---

### 🚀 Non-Functional Requirements

| Requirement        | How It Was Addressed                                                                 |
|--------------------|--------------------------------------------------------------------------------------|
| **Security**        | Basic Auth (username/password) via Spring Security; endpoints require authentication |
| **Observability**   | Spring Actuator exposes health and metrics endpoints                                |
| **Documentation**   | Swagger UI is automatically generated at `/swagger-ui/index.html`                   |
| **Maintainability** | Layered architecture with `Controller → Service → Repository` separation            |
| **Portability**     | Docker containerization allows running the system in any environment                |

---

## ⚖️ Trade-offs and Compromises

### ⏱️ Due to Time Constraints:

| Trade-off                            | Explanation                                                                                  |
|--------------------------------------|----------------------------------------------------------------------------------------------|
| **H2 instead of PostgreSQL**         | H2 was chosen for simplicity, but is not production-ready due to memory-only storage.        |
| **Basic Auth instead of JWT**        | Basic Auth was quicker to implement; a production system should use OAuth2 or JWT-based auth. |
| **No concurrency handling**          | Operations like transfer do not yet include transactional isolation (e.g., using `@Transactional`). |
| **Limited validation & error handling** | Input validation and error responses are minimal and could be expanded.                       |
| **No pagination/filtering**          | Endpoints like transaction history assume small data size; no pagination/filtering added.    |

---

## 📌 Next Steps (If More Time Were Available)

- Migrate to PostgreSQL and support persistent storage
- Implement JWT token authentication
- Add transaction-level locking and `@Transactional` consistency
- Enable pagination and filtering on transaction history
- Improve test coverage with integration and load tests
- Add CI/CD pipeline and deploy on cloud infrastructure
- Change design arch to async processing and messaging

---

## 🔄 Future Architecture: Asynchronous Messaging with Kafka

To support high throughput and decoupled services, the system can be evolved to an **event-driven architecture** using a message broker like **Apache Kafka**, **RabbitMQ**, or **Amazon SNS/SQS**.

### Benefits:

- ✅ Decouple synchronous operations like deposit, withdrawal, and transfer
- ✅ Improve system scalability and elasticity under high load
- ✅ Enable better observability and traceability via event logs
- ✅ Prepare the system for microservices evolution

### Example:

- Controllers publish events to a Kafka topic (e.g., `wallet-transactions`)
- A consumer service processes the transaction asynchronously and updates the database
- A Dead Letter Queue (DLQ) can be added for failed messages

### Potential Technologies:

- Apache Kafka with Spring Kafka
- RabbitMQ with Spring AMQP
- AWS SNS + SQS
- Debezium + Kafka for CDC (Change Data Capture)

This shift would allow the wallet system to scale horizontally and maintain responsiveness under pressure, while preparing for distributed or microservice architecture.
