# Kafka to ActiveMQ Bridge (Spring Boot + Apache Camel)

This project provides a maintainable, profile-driven integration service that:
1. Consumes messages from Kafka topics.
2. Applies enrichment.
3. Retries ActiveMQ publish failures with exponential backoff (configurable).
4. Uses manual Kafka offset commit only after successful ActiveMQ publish.
5. Throttles outbound flow to protect ActiveMQ.
6. Publishes enriched messages to ActiveMQ queues.

## Design highlights

- **Profile-driven pipelines**: Routes are generated from `integration.pipelines` configuration, so adding a new environment/profile is done by adding a new `application-<profile>.yml`.
- **Separation of concerns**:
  - `route` package: transport wiring and flow orchestration.
  - `enrichment` package: payload enrichment strategy (`MessageEnricher` extension point).
  - `config` package: externalized settings and infrastructure beans.
- **Reliability**: per-pipeline retry policy (`maxRedeliveries`, `redeliveryDelayMs`, `backOffMultiplier`) for ActiveMQ delivery failures.
- **Manual offset control**: Kafka offsets are committed manually only after successful downstream processing.
- **Throttling**: Camel `throttle` EIP with configurable `maxMessages` and `periodMs` per pipeline.

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker + Docker Compose

## Run infrastructure locally

```bash
docker compose up -d
```

Services:
- Kafka: `localhost:9092`
- ActiveMQ broker: `tcp://localhost:61616`
- ActiveMQ web console: `http://localhost:8161` (`admin`/`admin`)

## Run application locally

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## Send a test message to Kafka

With the Kafka container running:

```bash
docker exec -i kafka kafka-console-producer.sh --bootstrap-server localhost:9092 --topic orders.incoming
```

Paste sample JSON:

```json
{"orderId":"A1001","customerId":"C88","amount":120.5}
```

The app enriches and forwards it to ActiveMQ queue `orders.enriched`.

## Onboarding a new profile (no code changes)

1. Create `src/main/resources/application-<new-profile>.yml`.
2. Define `kafka.bootstrap-servers`, `activemq.*`, and one or more `integration.pipelines` entries.
3. Run with that profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=<new-profile>
```

## Extending enrichment

Add a new bean implementing `MessageEnricher`; it will be automatically chained by Spring.
