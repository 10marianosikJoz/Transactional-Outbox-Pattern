#  Transactional Outbox Pattern with Kafka & Consumer-Side Deduplication
## 📘 Technology stack
* Java 21
* Spring Boot 4.0
* Spring Data JPA 4.0
* Apache Kafka
* PostgreSQL
* Testcontainers

---

## 📦 Project Structure

The project consists of three modules, representing two microservices and a testing module:
- **order-service** – a microservice responsible for generating orders (producer).
- **payment-service** – a microservice acting as a consumer, responsible for handling payments.
- **integration-tests** – a module containing only integration tests, allowing for quick and efficient verification of interactions between microservices without the need to run the full production environment.

This structure allows for independent development and testing of each microservice while keeping integration testing simple and fast.

## 📘 Overview

This project provides a **complete, production-ready implementation of the Transactional Outbox Pattern** with:

- **Transactional Outbox table**
- **Background publisher to Kafka**
- **At-least-once event delivery**
- **Consumer-side deduplication using event IDs**
- **Idempotent domain logic on the consumer side**

It ensures **reliable, atomic propagation of domain events** from a relational database to Kafka.


## 🧠 Why Outbox Pattern?

When you save data in your database and publish an event to Kafka within the same business operation, **you cannot rely on distributed transactions**.

💣 The classic failure scenario:

1. DB transaction commits
2. Kafka publish fails  
   ➡ Event is lost

Or:

1. DB transaction rolls back
2. Kafka publish succeeds  
   ➡ Message is inconsistent with database

**The Outbox Pattern solves these issues.**

---

## 🏗 How This Implementation Works

### 1️⃣ A business transaction writes:
- a domain aggregate (e.g., `Order`)
- a corresponding **outbox event**

Both are stored **atomically** in the same DB transaction.

### 2️⃣ A background worker (scheduler) scans the Outbox table:
- selects events with status `NEW` or `FAILED`
- publishes them to Kafka
- updates status to `SENT` or `FAILED`

### 3️⃣ Kafka Consumer:
- extracts unique `event-id` from Kafka headers
- checks if it was processed before
- processes the event **exactly once**
- records the event in a `processed_message` table

### 4️⃣ Consumer’s domain logic is **idempotent**:
- if the projection already exists → do nothing
- if not → create it

---

## 🔐 What Problems This Protects You Against

This implementation protects against:

### ✔ Lost events
Events are stored in DB before being sent.

### ✔ Duplicate events in Kafka
Publisher may send the same event multiple times (at-least-once delivery).  
Consumer deduplicates based on event ID.

### ✔ Inconsistent reads
Consumers update projection/store only once because logic is idempotent.

### ✔ Partial failure scenarios
Retry logic ensures events eventually reach Kafka.

### ✔ Consumer crashes
Deduplication ensures reprocessing does no harm.

### ✔ Producer crashes
Unsent events remain in Outbox until retried.

---

```text
                     ┌──────────────────────────────┐
                     │         Order Service        │
 HTTP POST           │  --------------------------  │
────────────►        │  - Save Order                │
                     │  - Write OutboxEvent         │
                     └───────────────┬──────────────┘
                                     │
                                     │ DB Transaction (Atomic)
                                     ▼
                     ┌──────────────────────────────┐
                     │         Outbox Table         │
                     │  status: NEW / FAILED        │
                     └───────────────┬──────────────┘
                                     │  Scheduler
                                     ▼
                     ┌──────────────────────────────┐
                     │       Outbox Publisher       │
                     │  --------------------------  │
                     │  Reads NEW/FAILED events     │
                     │  Sends to Kafka              │
                     │  Updates status to SENT      │
                     └───────────────┬──────────────┘
                                     │
                                     ▼
                     ┌──────────────────────────────┐
                     │          Kafka Topic         │
                     └───────────────┬──────────────┘
                                     │
                                     ▼
                     ┌──────────────────────────────┐
                     │        Kafka Consumer        │
                     │  --------------------------  │
                     │  Deduplicate event-id        │
                     │  Idempotent business logic   │
                     │  Write projection (if absent)│
                     └──────────────────────────────┘
```

## 🚀 How to Run

To run the project, you have two options:

### 1. Using Docker Compose

- Make sure you have Docker and Docker Compose installed.  
- Prepare your environment variables file (e.g., `.env`) with the necessary configuration. **Note:** The `.env` file is not included in the repository for security reasons, so you need to create it yourself.  
- Start the services in detached mode:

```bash
docker-compose up -d
```

### 2. Testing the Order Service

Once the services are running, you can test creating an order with a POST request to the Order service:

POST http://localhost:8080/orders
Content-Type: application/json

{
"productId": "200",
"quantity": 1
}

After sending the request, you can verify the results:

- Check that the order has been saved in the PostgreSQL database.
- Confirm that the corresponding payment event has been processed by the payment service.

