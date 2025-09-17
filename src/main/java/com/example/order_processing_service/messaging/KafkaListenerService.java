package com.example.order_processing_service.messaging;

import com.example.order_processing_service.external.impl.InventoryServiceImpl;
import com.example.order_processing_service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.support.KafkaHeaders;
@Service
public class KafkaListenerService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private InventoryServiceImpl inventoryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "order-events", groupId = "order-group")
    public void consume(@Header(KafkaHeaders.RECEIVED_KEY) String key, String message) {
        if ("order.created".equals(key)) {
            System.out.println("Order created: " + message);

        } else if ("order.failed".equals(key)) {
            System.out.println("Order failed: " + message);
        }
    }
}


