package com.example.kafka2activemq.route;

import com.example.kafka2activemq.config.IntegrationProperties;
import com.example.kafka2activemq.config.IntegrationProperties.Pipeline;
import com.example.kafka2activemq.config.IntegrationProperties.Retry;
import com.example.kafka2activemq.enrichment.EnrichmentService;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class KafkaToActiveMqRouteBuilder extends RouteBuilder {

    private final IntegrationProperties integrationProperties;
    private final EnrichmentService enrichmentService;
    private final KafkaManualCommitProcessor manualCommitProcessor;

    public KafkaToActiveMqRouteBuilder(IntegrationProperties integrationProperties,
                                       EnrichmentService enrichmentService,
                                       KafkaManualCommitProcessor manualCommitProcessor) {
        this.integrationProperties = integrationProperties;
        this.enrichmentService = enrichmentService;
        this.manualCommitProcessor = manualCommitProcessor;
    }

    @Override
    public void configure() {
        for (Pipeline pipeline : integrationProperties.getPipelines()) {
            if (!pipeline.isEnabled()) {
                continue;
            }

            validate(pipeline);

            Retry retry = pipeline.getRetry();

            from(kafkaUri(pipeline))
                .routeId("kafka-to-activemq-" + pipeline.getId())
                .errorHandler(defaultErrorHandler()
                    .maximumRedeliveries(retry.getMaxRedeliveries())
                    .redeliveryDelay(retry.getRedeliveryDelayMs())
                    .useExponentialBackOff()
                    .backOffMultiplier(retry.getBackOffMultiplier())
                    .retryAttemptedLogLevel(LoggingLevel.WARN)
                    .logExhaustedMessageHistory(true))
                .setProperty("pipelineId", constant(pipeline.getId()))
                .log("Received message from Kafka topic ${headers[kafka.TOPIC]} for pipeline ${exchangeProperty.pipelineId}")
                .process(exchange -> {
                    String rawPayload = exchange.getIn().getBody(String.class);
                    String enriched = enrichmentService.enrichPayload(rawPayload, pipeline.getId());
                    exchange.getMessage().setBody(enriched);
                    exchange.getMessage().setHeader("Content-Type", "application/json");
                })
                .throttle(pipeline.getThrottle().getMaxMessages())
                .timePeriodMillis(pipeline.getThrottle().getPeriodMs())
                .asyncDelayed()
                .to("jms:queue:" + pipeline.getActiveMqDestination())
                .process(manualCommitProcessor)
                .log("Sent enriched message to ActiveMQ queue " + pipeline.getActiveMqDestination() + " and committed Kafka offset manually");
        }
    }

    private void validate(Pipeline pipeline) {
        if (!StringUtils.hasText(pipeline.getId())
                || !StringUtils.hasText(pipeline.getKafkaTopic())
                || !StringUtils.hasText(pipeline.getKafkaGroupId())
                || !StringUtils.hasText(pipeline.getActiveMqDestination())) {
            throw new IllegalStateException("Invalid pipeline configuration: id, kafkaTopic, kafkaGroupId and activeMqDestination are required");
        }
    }

    private String kafkaUri(Pipeline pipeline) {
        return "kafka:"
                + pipeline.getKafkaTopic()
                + "?groupId=" + pipeline.getKafkaGroupId()
                + "&autoOffsetReset=earliest"
                + "&allowManualCommit=true"
                + "&autoCommitEnable=false"
                + "&breakOnFirstError=true"
                + "&valueDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
                + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer";
    }
}
