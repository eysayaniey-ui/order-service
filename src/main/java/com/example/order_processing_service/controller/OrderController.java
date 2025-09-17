package com.example.order_processing_service.controller;

import com.example.order_processing_service.dtos.OrderDto;
import com.example.order_processing_service.dtos.OrderResponse;
import com.example.order_processing_service.entity.OrderEntity;
import com.example.order_processing_service.services.impl.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping
    public Optional<OrderEntity> findByOrderID(@RequestParam String id) {
        return orderService.findByOrderID(id);
    }
    @PostMapping
    public ResponseEntity<OrderResponse>createOrder(@RequestBody OrderDto dto) {
        OrderEntity orderEntity = orderService.createOrder(dto);
        return ResponseEntity.ok(new OrderResponse(orderEntity.getId(),orderEntity.getStatus()));
    }
    @PostMapping("/batch-upload")
    @Operation(summary = "Upload CSV file")
    public ResponseEntity<?> batchUpload(@Parameter(description = "CSV file to upload", required = true)
                                             @RequestParam("file") MultipartFile file) throws IOException {
        try{
            List<OrderEntity> orders = orderService.createOrderByCsvUpload(file);
            return ResponseEntity.ok(orders);
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        }

    }
    @PostMapping("/daily-summary")
    public ResponseEntity<?> writeDailySummary(@RequestParam(defaultValue = "csv") String format) {
        try {
            orderService.writeDailySummaryToFile(format, "src/main/resources");
            return ResponseEntity.ok("Daily summary written successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while writing daily summary: " + e.getMessage());
        }
    }
}
