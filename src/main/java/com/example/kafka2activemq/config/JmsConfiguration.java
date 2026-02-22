package com.example.kafka2activemq.config;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JmsConfiguration {

    @Bean
    public ConnectionFactory activeMqConnectionFactory(
            @Value("${activemq.broker-url}") String brokerUrl,
            @Value("${activemq.user:admin}") String user,
            @Value("${activemq.password:admin}") String password) {
        return new ActiveMQConnectionFactory(user, password, brokerUrl);
    }
}
