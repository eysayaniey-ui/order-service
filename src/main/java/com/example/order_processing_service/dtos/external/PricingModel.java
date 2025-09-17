package com.example.order_processing_service.dtos.external;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PricingModel {
    private String itemId;
    private BigDecimal price;
    private String currency;
    private boolean available;
    private int discount;
    private BigDecimal finalPrice;
}