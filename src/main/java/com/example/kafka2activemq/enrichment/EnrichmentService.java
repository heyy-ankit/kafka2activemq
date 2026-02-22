package com.example.kafka2activemq.enrichment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class EnrichmentService {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };

    private final ObjectMapper objectMapper;
    private final List<MessageEnricher> enrichers;

    public EnrichmentService(ObjectMapper objectMapper, List<MessageEnricher> enrichers) {
        this.objectMapper = objectMapper;
        this.enrichers = enrichers;
    }

    public String enrichPayload(String rawPayload, String pipelineId) {
        Map<String, Object> message = parsePayload(rawPayload);
        Map<String, Object> enriched = message;

        for (MessageEnricher enricher : enrichers) {
            enriched = enricher.enrich(enriched, pipelineId);
        }

        try {
            return objectMapper.writeValueAsString(enriched);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to serialize enriched message", ex);
        }
    }

    private Map<String, Object> parsePayload(String rawPayload) {
        try {
            return objectMapper.readValue(rawPayload, MAP_TYPE);
        } catch (JsonProcessingException ex) {
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("payload", rawPayload);
            fallback.put("contentType", "text/plain");
            return fallback;
        }
    }
}
