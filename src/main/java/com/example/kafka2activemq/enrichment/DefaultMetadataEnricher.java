package com.example.kafka2activemq.enrichment;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class DefaultMetadataEnricher implements MessageEnricher {

    @Override
    public Map<String, Object> enrich(Map<String, Object> message, String pipelineId) {
        Map<String, Object> enriched = new LinkedHashMap<>(message);
        enriched.putIfAbsent("enrichedAt", Instant.now().toString());
        enriched.putIfAbsent("pipelineId", pipelineId);
        return enriched;
    }
}
