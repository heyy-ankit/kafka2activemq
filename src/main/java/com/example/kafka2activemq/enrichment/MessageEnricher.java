package com.example.kafka2activemq.enrichment;

import java.util.Map;

public interface MessageEnricher {

    Map<String, Object> enrich(Map<String, Object> message, String pipelineId);
}
