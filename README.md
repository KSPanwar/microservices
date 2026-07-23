# Microservices Platform

A hands-on microservices project built with Spring Boot to explore service-to-service communication, observability, containerization, and performance testing.

The project currently consists of three independent services:

- **Order Service** — Handles order creation and coordinates calls to Product and Inventory services.
- **Product Service** — Manages product data.
- **Inventory Service** — Manages inventory and quantity deduction.

Each service owns its own PostgreSQL database.

## Architecture

```text
                         ┌─────────────────┐
                         │   JMeter Client │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │  Order Service  │
                         │    :8080        │
                         └───────┬─────────┘
                                 │
                    ┌────────────┴────────────┐
                    │                         │
                    ▼                         ▼
             ┌──────────────┐         ┌────────────────┐
             │   Product    │         │    Inventory   │
             │   Service    │         │     Service    │
             │    :8081     │         │      :8082     │
             └──────┬───────┘         └───────┬────────┘
                    │                         │
                    ▼                         ▼
             ┌──────────────┐         ┌────────────────┐
             │ Product DB   │         │  Inventory DB  │
             │  PostgreSQL  │         │   PostgreSQL   │
             └──────────────┘         └────────────────┘

                         ┌──────────────────────┐
                         │      Order DB         │
                         │      PostgreSQL       │
                         └──────────▲───────────┘
                                    │
                                    │
                             Order Service
```

The current order flow is synchronous:

```text
Client
  │
  ▼
Order Service
  │
  ├── GET Product Service
  │
  ├── PUT Inventory Service (deduct quantity)
  │
  └── Save Order
```

## Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Spring `RestClient`
- Docker
- Docker Compose
- Prometheus
- Grafana
- Loki
- Promtail
- Apache JMeter

## Service Communication

The Order Service communicates with Product and Inventory services using Spring's `RestClient`.

The current synchronous flow is:

1. Receive an order request.
2. Fetch the product from Product Service.
3. Deduct inventory quantity through Inventory Service.
4. Create and persist the order.
5. Return the order response.

Each service exposes its own REST API and maintains its own database.

## Trace ID

A custom `X-Trace-Id` is propagated across service calls.

If an incoming request does not contain a trace ID, the service generates one.

The trace ID is:

- Added to the response header.
- Stored in MDC.
- Included in application logs.
- Forwarded to downstream services.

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

## Observability

The project includes a basic observability stack:

```text
Microservices
    │
    ├── Logs ──► Promtail ──► Loki ──► Grafana
    │
    └── Metrics ──► Prometheus ──► Grafana
```

### Logging

Centralized logging is implemented using:

- Loki
- Promtail
- Grafana

Logs from all microservices can be viewed from Grafana.

Logs can be filtered by service and searched using the trace ID.

### Metrics

Prometheus collects application metrics from the Spring Boot Actuator Prometheus endpoint.

Grafana is used to visualize metrics such as:

- Request count
- Request rate
- Service-level metrics
- Application latency
- JVM metrics
- Resource utilization

## Testing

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

### Baseline Test Results

| Concurrent Users | Total Requests | Ramp-up | Avg | P90 | P95 | P99 | Max | Throughput | Errors |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 10 | 1,000 | 5s | 4 ms | 6 ms | — | 9 ms | 41 ms | 204 req/s | 0% |
| 50 | 1,000 | 5s | 4 ms | 5 ms | 6 ms | 7 ms | 31 ms | 201.15 req/s | 0% |
| 1,000 | 10,000 | 30s | 1 ms | 3 ms | 3 ms | 4 ms | 38 ms | 333.5 req/s | 0% |

### High-Concurrency Stress Test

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

## Docker

The services and infrastructure can be run using Docker Compose.

The Compose environment includes:

- Order Service
- Product Service
- Inventory Service
- PostgreSQL database for each service
- Prometheus
- Grafana
- Loki
- Promtail

Each service runs independently and communicates with other services using Docker Compose service names.

## Project Goals

This project is being developed as a practical exploration of distributed systems and microservices.

The learning goals include:

- Microservice boundaries
- Database-per-service architecture
- Synchronous service communication
- Distributed tracing concepts
- Centralized logging
- Metrics and monitoring
- Performance testing
- Load testing
- Identifying scalability bottlenecks
- Containerization

## Next Step: Kafka

The current implementation uses synchronous REST communication.

The next phase is to introduce Apache Kafka and explore an event-driven architecture.

The goal is to compare:

```text
Synchronous

Order Service
   │
   ├── REST ──► Product Service
   │
   └── REST ──► Inventory Service
```

with:

```text
Event-Driven

Order Service
      │
      ▼
    Kafka
      │
      ├──► Product Consumer
      │
      └──► Inventory Consumer
```

The Kafka phase will focus on:

- Producers and consumers
- Topics
- Partitions
- Consumer groups
- Offsets
- Consumer lag
- Retry handling
- Idempotency
- Asynchronous processing
- Comparing synchronous and asynchronous architectures
- Performance testing the new architecture
