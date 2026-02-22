package com.example.kafka2activemq.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "integration")
public class IntegrationProperties {

    private List<Pipeline> pipelines = new ArrayList<>();

    public List<Pipeline> getPipelines() {
        return pipelines;
    }

    public void setPipelines(List<Pipeline> pipelines) {
        this.pipelines = pipelines;
    }

    public static class Pipeline {
        private String id;
        private boolean enabled = true;
        private String kafkaTopic;
        private String kafkaGroupId;
        private String activeMqDestination;
        private Throttle throttle = new Throttle();
        private Retry retry = new Retry();

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getKafkaTopic() {
            return kafkaTopic;
        }

        public void setKafkaTopic(String kafkaTopic) {
            this.kafkaTopic = kafkaTopic;
        }

        public String getKafkaGroupId() {
            return kafkaGroupId;
        }

        public void setKafkaGroupId(String kafkaGroupId) {
            this.kafkaGroupId = kafkaGroupId;
        }

        public String getActiveMqDestination() {
            return activeMqDestination;
        }

        public void setActiveMqDestination(String activeMqDestination) {
            this.activeMqDestination = activeMqDestination;
        }

        public Throttle getThrottle() {
            return throttle;
        }

        public void setThrottle(Throttle throttle) {
            this.throttle = throttle;
        }

        public Retry getRetry() {
            return retry;
        }

        public void setRetry(Retry retry) {
            this.retry = retry;
        }
    }

    public static class Throttle {
        private int maxMessages = 100;
        private long periodMs = 1000;

        public int getMaxMessages() {
            return maxMessages;
        }

        public void setMaxMessages(int maxMessages) {
            this.maxMessages = maxMessages;
        }

        public long getPeriodMs() {
            return periodMs;
        }

        public void setPeriodMs(long periodMs) {
            this.periodMs = periodMs;
        }
    }

    public static class Retry {
        private int maxRedeliveries = 3;
        private long redeliveryDelayMs = 1000;
        private double backOffMultiplier = 2.0;

        public int getMaxRedeliveries() {
            return maxRedeliveries;
        }

        public void setMaxRedeliveries(int maxRedeliveries) {
            this.maxRedeliveries = maxRedeliveries;
        }

        public long getRedeliveryDelayMs() {
            return redeliveryDelayMs;
        }

        public void setRedeliveryDelayMs(long redeliveryDelayMs) {
            this.redeliveryDelayMs = redeliveryDelayMs;
        }

        public double getBackOffMultiplier() {
            return backOffMultiplier;
        }

        public void setBackOffMultiplier(double backOffMultiplier) {
            this.backOffMultiplier = backOffMultiplier;
        }
    }
}
