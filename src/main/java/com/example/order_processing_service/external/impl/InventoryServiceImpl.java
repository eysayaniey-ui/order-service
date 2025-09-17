package com.example.order_processing_service.external.impl;

import com.example.order_processing_service.dtos.external.InventoryModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class InventoryServiceImpl {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${mock.inventory.api.url}")
    private String inventoryApiUrl;
    private final Map<String, Integer> inventoryMap = new ConcurrentHashMap<>();


    public synchronized Integer getAvailableStockByItemId(String sku) {
    String url = inventoryApiUrl + "?itemId=" + sku;
        try {
            InventoryModel[] inventoryArray = restTemplate.getForObject(url, InventoryModel[].class);
            if (inventoryArray != null && inventoryArray.length > 0) {
                for (InventoryModel model : inventoryArray) {
                    inventoryMap.put(model.getItemId(), model.getNewStock());
                    if (sku.equals(model.getItemId())) {
                        return model.getNewStock();
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Error while fetching inventory from external API: " + ex.getMessage());
        }
    return inventoryMap.getOrDefault(sku, 0);
    }
}
