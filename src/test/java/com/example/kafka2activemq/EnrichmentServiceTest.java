package com.example.kafka2activemq;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.kafka2activemq.enrichment.DefaultMetadataEnricher;
import com.example.kafka2activemq.enrichment.EnrichmentService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnrichmentServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldEnrichJsonPayload() throws Exception {
        EnrichmentService enrichmentService = new EnrichmentService(objectMapper, List.of(new DefaultMetadataEnricher()));

        String result = enrichmentService.enrichPayload("{\"orderId\":\"123\"}", "orders-local");

        JsonNode node = objectMapper.readTree(result);
        assertThat(node.get("orderId").asText()).isEqualTo("123");
        assertThat(node.get("pipelineId").asText()).isEqualTo("orders-local");
        assertThat(node.hasNonNull("enrichedAt")).isTrue();
    }

    @Test
    void shouldWrapTextPayload() throws Exception {
        EnrichmentService enrichmentService = new EnrichmentService(objectMapper, List.of(new DefaultMetadataEnricher()));

        String result = enrichmentService.enrichPayload("plain-text", "orders-local");

        JsonNode node = objectMapper.readTree(result);
        assertThat(node.get("payload").asText()).isEqualTo("plain-text");
        assertThat(node.get("contentType").asText()).isEqualTo("text/plain");
    }
}
