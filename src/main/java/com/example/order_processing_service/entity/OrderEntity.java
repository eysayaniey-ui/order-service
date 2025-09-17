package com.example.order_processing_service.entity;

import com.example.order_processing_service.dtos.OrderDto;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@Table(name = "ORDER_ENTITY")
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String orderId;
    private String customerId;
    private String status;
    private Timestamp createdAt;
    private BigDecimal price;
    @ElementCollection
    private List<Item> itemList;
    @Embedded
    private Address shippingAddress;

    public boolean hasItem(String itemId) {
        return false;
    }

    @Embeddable
    @Data
    public static class Address {
        private String street;
        private String city;
        private String state;
        private String zipCode;
    }
    @Embeddable
    @Data
    public static class Item {
        private String sku;
        private int quantity;
    }
}
