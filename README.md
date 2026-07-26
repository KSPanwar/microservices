# Microservices Platform

A hands-on microservices project built with Spring Boot to explore service-to-service communication, synchronous and event-driven architectures, observability, distributed tracing, containerization, Kafka, and performance testing.

The project currently consists of three independent services:

* **Order Service** — Handles order creation and coordinates calls to Product and Inventory services.
* **Product Service** — Manages product data.
* **Inventory Service** — Manages inventory and quantity deduction.

Each service owns its own PostgreSQL database.

The project currently supports two architectural approaches:

1. **Synchronous REST-based communication**
2. **Asynchronous event-driven communication using Apache Kafka**

The synchronous implementation is retained as the baseline architecture, while the Kafka implementation is used to explore asynchronous processing and compare the two approaches.

---

# Architecture

## Current Event-Driven Architecture

```text
                         ┌─────────────────┐
                         │   JMeter Client │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │  Order Service  │
                         │    :8080        │
                         └────────┬────────┘
                                  │
                                  │ OrderCreatedEvent
                                  ▼
                         ┌─────────────────┐
                         │      Kafka      │
                         │  order-events   │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │ Inventory       │
                         │ Service :8082   │
                         └────────┬────────┘
                                  │
                                  │ InventoryUpdatedEvent
                                  ▼
                         ┌─────────────────┐
                         │      Kafka      │
                         │ inventory-events│
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │  Order Service  │
                         │ Inventory Event │
                         │    Consumer     │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │    Order DB     │
                         │   PostgreSQL    │
                         └─────────────────┘
```

The event-driven order flow is:

```text
Client
  │
  ▼
Order Service
  │
  ├── GET Product Service
  │
  ├── Save Order
  │
  └── Publish OrderCreatedEvent
          │
          ▼
        Kafka
          │
          ▼
    Inventory Service
          │
          ├── Deduct inventory
          │
          └── Publish InventoryUpdatedEvent
                  │
                  ▼
                Kafka
                  │
                  ▼
             Order Service
                  │
                  └── Update Order Status
```

---

# Technology Stack

* Java 21
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Spring `RestClient`
* Apache Kafka
* Spring Kafka
* Docker
* Docker Compose
* Prometheus
* Grafana
* Loki
* Promtail
* Apache JMeter

---

# Synchronous Architecture

The original implementation uses synchronous REST communication between services.

```text
Client
  │
  ▼
Order Service
  │
  ├── GET Product Service
  │
  ├── PUT Inventory Service
  │
  └── Save Order
```

The synchronous implementation is retained as the baseline for comparing the behavior of the event-driven architecture.

## Service Communication

The Order Service communicates with Product and Inventory services using Spring's `RestClient`.

The synchronous flow is:

1. Receive an order request.
2. Fetch the product from Product Service.
3. Deduct inventory quantity through Inventory Service.
4. Create and persist the order.
5. Return the order response.

Each service exposes its own REST API and maintains its own database.

---

# Synchronous Architecture Trace ID

A custom `X-Trace-Id` is propagated across service calls.

If an incoming request does not contain a trace ID, the service generates one.

The trace ID is:

* Added to the response header.
* Stored in MDC.
* Included in application logs.
* Forwarded to downstream services.

This allows a request to be followed across:

```text
Order Service
      │
      ├──► Product Service
      │
      └──► Inventory Service
```

Example log:

```text
2026-07-23 05:07:56.270 INFO [ba901773-7741-4e0a-aae9-9b415b13a6f1]
Inventory updated successfully for productId=...
```

The same trace ID can be searched across centralized logs.

---

# Synchronous Architecture Observability

The project includes a basic observability stack:

```text
Microservices
    │
    ├── Logs ──► Promtail ──► Loki ──► Grafana
    │
    └── Metrics ──► Prometheus ──► Grafana
```

## Logging

Centralized logging is implemented using:

* Loki
* Promtail
* Grafana

Logs from all microservices can be viewed from Grafana.

Logs can be filtered by service and searched using the trace ID.

## Metrics

Prometheus collects application metrics from the Spring Boot Actuator Prometheus endpoint.

Grafana is used to visualize metrics such as:

* Request count
* Request rate
* Service-level metrics
* Application latency
* JVM metrics
* Resource utilization

---

# Synchronous Performance Testing

Apache JMeter was used to perform load and performance testing against the Order Service.

The main request flow under test was:

```text
JMeter
   │
   ▼
Order Service
   │
   ├──► Product Service
   │
   └──► Inventory Service
```

## Baseline Test Results

| Concurrent Users | Total Requests | Ramp-up |  Avg |  P90 |  P95 |  P99 |   Max |   Throughput | Errors |
| ---------------: | -------------: | ------: | ---: | ---: | ---: | ---: | ----: | -----------: | -----: |
|               10 |          1,000 |      5s | 4 ms | 6 ms |    — | 9 ms | 41 ms |    204 req/s |     0% |
|               50 |          1,000 |      5s | 4 ms | 5 ms | 6 ms | 7 ms | 31 ms | 201.15 req/s |     0% |
|            1,000 |         10,000 |     30s | 1 ms | 3 ms | 3 ms | 4 ms | 38 ms |  333.5 req/s |     0% |

## High-Concurrency Stress Test

A higher-concurrency test was also attempted with:

```text
Threads: 10,000
Ramp-up: 30 seconds
Loop count: 10
Expected requests: 100,000
```

The initial GUI-based test became unresponsive.

The test was then moved to JMeter CLI/non-GUI mode. At that point, the load generator itself reached an operating-system native-thread limit:

```text
pthread_create failed (EAGAIN)
```

JMeter was able to start approximately 4,061 threads before the OS rejected additional native threads.

Observed results at that point were approximately:

```text
Average latency: 6482 ms
Throughput:      471 req/s
Errors:          0%
```

This demonstrated two important points:

1. The synchronous architecture experiences significant latency increases under high concurrency.
2. The load generator can itself become a bottleneck when attempting to create thousands of native threads.

For large-scale load testing, a distributed load-testing setup or multiple load generators would be more appropriate.

---

# Asynchronous Architecture

The project was extended with Apache Kafka to introduce event-driven communication between services.

The asynchronous architecture removes the direct synchronous dependency between Order Service and Inventory Service for inventory processing.

The primary Kafka topics are:

```text
order-events
inventory-events
```

## Order Creation Flow

When an order is created, Order Service publishes an `OrderCreatedEvent`:

```text
Order Service
     │
     │ OrderCreatedEvent
     ▼
Kafka: order-events
     │
     ▼
Inventory Service Consumer
```

The event contains:

```text
orderId
customerId
productId
quantity
```

## Inventory Update Flow

Inventory Service consumes the order event and attempts to deduct inventory.

It then publishes an `InventoryUpdatedEvent`:

```text
Inventory Service
     │
     ├── Inventory available
     │       │
     │       └── status = CONFIRMED
     │
     └── Inventory unavailable
             │
             └── status = FAILED
                    │
                    ▼
              Kafka: inventory-events
                    │
                    ▼
              Order Service Consumer
```

The inventory event contains:

```text
orderId
productId
quantity
status
```

Order Service consumes this event and updates the order status:

```text
InventoryUpdatedEvent
        │
        ├── CONFIRMED ──► OrderStatus.COMPLETED
        │
        └── FAILED ─────► OrderStatus.FAILED
```

---

# Kafka Consumer Groups

The project uses Kafka consumer groups to identify service consumers.

Current consumer groups include:

```text
inventory-service
order-service
```

The Inventory Service consumes:

```text
order-events
```

using:

```text
group.id = inventory-service
```

The Order Service consumes:

```text
inventory-events
```

using:

```text
group.id = order-service
```

Kafka automatically registers the consumer group when the Spring Kafka application starts and the `@KafkaListener` connects to Kafka.

---

# Kafka Trace ID Propagation

The custom `X-Trace-Id` is also propagated through Kafka messages.

The trace ID is retrieved from MDC when publishing an event and added as a Kafka message header.

Example:

```text
X-Trace-Id:
21095985-8b92-4c92-9dde-8309b639bee2
```

The message also contains Spring's JSON type metadata.

Example Kafka message:

```text
X-Trace-Id:21095985-8b92-4c92-9dde-8309b639bee2
spring_json_header_types:
{"X-Trace-Id":"java.lang.String"}

__TypeId__:
com.example.order_service.event.OrderCreatedEvent
```

The consuming service extracts the trace ID from the Kafka header and places it back into MDC.

This allows asynchronous processing to maintain traceability across service boundaries:

```text
HTTP Request
     │
     │ X-Trace-Id
     ▼
Order Service
     │
     │ Kafka Header
     ▼
Kafka
     │
     │ X-Trace-Id
     ▼
Inventory Service
     │
     │ Kafka Header
     ▼
Kafka
     │
     │ X-Trace-Id
     ▼
Order Service
```

This provides a consistent correlation path across both synchronous HTTP calls and asynchronous Kafka messages.

---

# Asynchronous Performance Testing

The asynchronous implementation was also tested using Apache JMeter.

The testing process was performed incrementally, increasing load from lower concurrency levels toward higher concurrency.

The following results were observed during the asynchronous testing process.

## Incremental Load Results

### Test 1

```text
Average:     8 ms
Minimum:     3 ms
Maximum:     67 ms
P90:         12 ms
P95:         15 ms
P99:         17 ms
Throughput:  33.6 req/s
Errors:      0.00%
```

### Test 2

```text
Average:     3 ms
Median:      3 ms
Minimum:     0 ms
Maximum:     31 ms
P90:         6 ms
P95:         7 ms
P99:         11 ms
Throughput:  166 req/s
Errors:      0%
```

### Test 3

```text
Average:     5 ms
Median:      5 ms
P90:         16 ms
P95:         27 ms
P99:         51 ms
Throughput:  1662.3 req/s
Errors:      0.00%
```

### Final High-Load Run

During the final high-load test, JMeter reached approximately:

```text
Requests processed before load generator collapse: 40,680
```

Observed metrics at that point were:

```text
Average:     2 ms
Median:      2 ms
P90:         4 ms
P95:         5 ms
P99:         9 ms
Maximum:     145 ms
Throughput:  333.4 req/s
Errors:      0.00%
```

The JMeter load generator subsequently collapsed after approximately 40,680 requests.

The observed application-side metrics before the load generator failure were:

* **Average latency:** 2 ms
* **Median latency:** 2 ms
* **P99 latency:** 9 ms
* **Maximum latency:** 145 ms
* **Throughput:** 333.4 requests/sec
* **Error rate:** 0%

This indicates that the system continued to process requests without application-level errors until the load generator became the limiting factor.

---

# Docker Resource Utilization

During performance testing, Docker resource utilization was monitored.

Representative resource utilization observed during testing:

| Container            |    CPU |    Memory |
| -------------------- | -----: | --------: |
| Order Service        | 65.07% | 728.6 MiB |
| Inventory Service    | 32.02% | 523.8 MiB |
| Product Service      |  0.08% | 500.3 MiB |
| Kafka                | 31.27% | 1.272 GiB |
| Order PostgreSQL     | 22.70% | 74.06 MiB |
| Inventory PostgreSQL |  8.07% | 36.36 MiB |
| Redis                |  2.31% |    11 MiB |
| Prometheus           |  0.32% | 37.55 MiB |
| Grafana              |  0.40% | 102.9 MiB |
| Loki                 |  1.83% | 344.3 MiB |
| Promtail             | 21.37% | 73.93 MiB |

The highest observed application resource utilization was concentrated around:

```text
Order Service
    CPU:    ~65%
    Memory: ~729 MiB

Inventory Service
    CPU:    ~32%
    Memory: ~524 MiB

Kafka
    CPU:    ~31%
    Memory: ~1.27 GiB
```

This provides an initial baseline for identifying resource bottlenecks as load increases.

---

# Synchronous vs Asynchronous Architecture

The project now supports two communication models.

## Synchronous

```text
Client
   │
   ▼
Order Service
   │
   ├── REST ──► Product Service
   │
   └── REST ──► Inventory Service
                    │
                    ▼
                 Response
                    │
                    ▼
              Order Service
```

Characteristics:

* Immediate response from downstream services.
* Direct service-to-service dependency.
* Request latency includes downstream service latency.
* Failures propagate directly through the request path.
* Simpler request flow.
* Easier to reason about initially.
* High concurrency can increase request latency.

## Asynchronous

```text
Client
   │
   ▼
Order Service
   │
   ├── REST ──► Product Service
   │
   ├── Save Order
   │
   └── Publish OrderCreatedEvent
              │
              ▼
            Kafka
              │
              ▼
       Inventory Service
              │
              └── Publish InventoryUpdatedEvent
                        │
                        ▼
                      Kafka
                        │
                        ▼
                  Order Service
                        │
                        ▼
                 Update Order
```

Characteristics:

* Services communicate through events.
* Kafka decouples producers and consumers.
* Consumers process events independently.
* Consumer groups provide scalable consumption.
* Events can be retained and replayed.
* Processing is eventually consistent.
* Failures can be handled independently of the original request.
* Trace IDs are propagated through Kafka headers.
* The architecture introduces additional complexity around retries, idempotency, ordering, and failure handling.

---

# Docker

The services and infrastructure can be run using Docker Compose.

The Compose environment includes:

* Order Service
* Product Service
* Inventory Service
* PostgreSQL database for each service
* Apache Kafka
* Redis
* Prometheus
* Grafana
* Loki
* Promtail

Each service runs independently and communicates with other services using Docker Compose service names.

Kafka is configured with separate listener behavior for local development and Docker-based service communication.

Inside the Docker network, services communicate with Kafka using:

```text
kafka:9092
```

---

# Project Goals

This project is being developed as a practical exploration of distributed systems and microservices.

The learning goals include:

* Microservice boundaries
* Database-per-service architecture
* Synchronous service communication
* Event-driven architecture
* Apache Kafka
* Kafka producers and consumers
* Kafka topics
* Kafka partitions
* Consumer groups
* Kafka offsets
* Event-driven workflows
* Eventual consistency
* Distributed trace propagation
* Centralized logging
* Metrics and monitoring
* Performance testing
* Load testing
* Identifying scalability bottlenecks
* Containerization
* Docker resource monitoring
* Comparing synchronous and asynchronous architectures

---

# Future Improvements

The next phase of the project will focus on making the event-driven architecture more production-ready.

Planned areas include:

* Kafka retry handling
* Dead-letter topics
* Idempotent event processing
* Consumer error handling
* Consumer lag monitoring
* Kafka partitioning strategies
* Event ordering
* Transactional event publishing
* Outbox pattern
* Distributed tracing with OpenTelemetry
* Kafka metrics and observability
* Horizontal consumer scaling
* Distributed JMeter load testing
* Comparing synchronous and asynchronous throughput under identical workloads

The ultimate goal is to evolve the project from a basic microservices implementation into a more production-oriented distributed system while understanding the trade-offs between synchronous REST communication and asynchronous event-driven architecture.
