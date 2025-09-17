package com.example.order_processing_service.external.impl;// In PricingServiceImpl.java

import com.example.order_processing_service.dtos.external.PricingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
public class PricingServiceImpl {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${mock.pricing.api.url}")
    private String PriceApiUrl;

    public BigDecimal getFinalPriceByItemId(String itemId) {
        PricingModel[] pricingArray = restTemplate.getForObject(PriceApiUrl, PricingModel[].class);
        if (pricingArray == null) return null;
        return Arrays.stream(pricingArray)
                .filter(p -> p.getItemId().equals(itemId))
                .findFirst()
                .map(PricingModel::getFinalPrice)
                .orElse(null);
    }
}