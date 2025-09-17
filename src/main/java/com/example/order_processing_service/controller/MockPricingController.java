package com.example.order_processing_service.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
public class MockPricingController {

    @GetMapping(value = "/mock-pricing", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPricing() throws IOException {
        var resource = new ClassPathResource("pricing.json");
        return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
    }
}