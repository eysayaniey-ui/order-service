package com.example.order_processing_service.messaging;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaPublisher {
    private static final String TOPIC = "order-events";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publishOrderCreated(String orderJson) {
        kafkaTemplate.send(TOPIC, "order.created", orderJson);
    }

    public void publishOrderFailed(String orderJson) {
        kafkaTemplate.send(TOPIC, "order.failed", orderJson);
    }

}
