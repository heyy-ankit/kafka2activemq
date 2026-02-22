package com.example.kafka2activemq;

import com.example.kafka2activemq.config.IntegrationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(IntegrationProperties.class)
public class Kafka2ActiveMqApplication {

    public static void main(String[] args) {
        SpringApplication.run(Kafka2ActiveMqApplication.class, args);
    }
}
