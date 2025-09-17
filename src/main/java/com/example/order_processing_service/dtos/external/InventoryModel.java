package com.example.order_processing_service.dtos.external;

import lombok.Data;

@Data
public class InventoryModel {
    private String itemId;
    private Integer newStock;
    public InventoryModel(String itemId, Integer newStock) {
        this.itemId = itemId;
        this.newStock = newStock;
    }

}
