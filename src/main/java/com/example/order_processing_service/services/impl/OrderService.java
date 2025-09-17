package com.example.order_processing_service.services.impl;

import com.example.order_processing_service.dtos.OrderDto;
import com.example.order_processing_service.dtos.external.InventoryModel;
import com.example.order_processing_service.entity.OrderEntity;
import com.example.order_processing_service.external.impl.InventoryServiceImpl;
import com.example.order_processing_service.external.impl.PricingServiceImpl;
import com.example.order_processing_service.messaging.KafkaPublisher;
import com.example.order_processing_service.repository.OrderRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    @Autowired
    private final OrderRepository orderRepository;
    @Autowired
    private final InventoryServiceImpl inventoryService;
    @Autowired
    private final PricingServiceImpl pricing;
    @Autowired
    private KafkaPublisher kafkaPublisher;

    public OrderService(OrderRepository orderRepository, InventoryServiceImpl inventoryService, PricingServiceImpl pricing) {
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.pricing = pricing;
    }

    public OrderEntity createOrder(OrderDto dto) {
        try {
            BigDecimal totalPrice = BigDecimal.ZERO;
            boolean isSuccessful = true;
            for (OrderDto.Item item : dto.getItemList()) {
                Integer availableStock = inventoryService.getAvailableStockByItemId(item.getSku());
                if (availableStock == null || availableStock < item.getNewStock()) {

                    kafkaPublisher.publishOrderFailed("{\"orderId\":\"" + dto.getOrderId() + "\",\"reason\":\"Insufficient inventory for item: " + item.getSku() + "\"}");
                    isSuccessful = false;
                    throw new IllegalArgumentException("Insufficient inventory for item: " + item.getSku());
                }
                BigDecimal unitPrice = pricing.getFinalPriceByItemId(item.getSku());
                totalPrice = totalPrice.add(unitPrice.multiply(BigDecimal.valueOf(item.getNewStock())));
            }
            OrderEntity orderEntity = new OrderEntity();
            OrderEntity.Item item = new OrderEntity.Item();
            item.setSku(dto.getItemList().get(0).getSku());
            item.setQuantity(dto.getItemList().get(0).getNewStock());
            orderEntity.setItemList(List.of(item));
            if (orderRepository.findByOrderId(dto.getOrderId()).isPresent()) {
                throw new IllegalArgumentException("Order ID already exists: " + dto.getOrderId());
            }
            orderEntity.setOrderId(dto.getOrderId());
            OrderEntity.Address address = new OrderEntity.Address();
            OrderDto.Address dtoAddress = dto.getShippingAddress();
            address.setStreet(dtoAddress.getStreet());
            address.setCity(dtoAddress.getCity());
            address.setState(dtoAddress.getState());
            address.setZipCode(dtoAddress.getZipCode());
            orderEntity.setOrderId(dto.getOrderId());
            orderEntity.setCustomerId(dto.getCustomerId());
            orderEntity.setShippingAddress(address);
            orderEntity.setPrice(totalPrice);
            orderEntity.setStatus(isSuccessful ? "SUCCESSFUL" : "PENDING");
            orderEntity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            OrderEntity savedOrder = orderRepository.save(orderEntity);
            kafkaPublisher.publishOrderCreated("{ \"orderId\":\"" + orderEntity.getOrderId() +
                    "\", \"customerId\":\"" + orderEntity.getCustomerId() +
                    "\", \"items\":" + orderEntity.getItemList() +
                    ", \"total\":" + orderEntity.getPrice() +
                    ", \"createdAt\":\"" + orderEntity.getCreatedAt().toInstant().toString() + "\" }");
            return savedOrder;
        } catch (Exception e) {
            kafkaPublisher.publishOrderFailed("{\"orderId\":\"" + dto.getOrderId() + "\",\"reason\":\"" + e.getMessage() + "\"}");
            throw e;
        }
    }

    public List<OrderEntity> createOrderByCsvUpload(MultipartFile file) {
        try {
            List<OrderEntity> orders = new ArrayList<>();
            var reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                    .withDelimiter(',')
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim());
            for (var line : csvParser) {
                OrderEntity entity = new OrderEntity();
                OrderEntity.Item item = new OrderEntity.Item();
                entity.setOrderId(line.get("orderId"));
                entity.setCustomerId(line.get("customerId"));
                item.setSku(line.get("sku"));
                item.setQuantity(Integer.parseInt(line.get("qty")));
                entity.setItemList(List.of(item));
                OrderEntity.Address address = new OrderEntity.Address();
                address.setStreet(line.get("street"));
                address.setCity(line.get("city"));
                address.setState(line.get("state"));
                address.setZipCode(line.get("zip"));
                entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
                entity.setShippingAddress(address);
                BigDecimal unitPrice = pricing.getFinalPriceByItemId(item.getSku());
                BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                entity.setPrice(totalPrice);
                entity.setStatus("SUCCESSFUL");
                orders.add(entity);
            }
            return orderRepository.saveAll(orders);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to process CSV upload: " + e.getMessage(), e);
        }
    }

    public Optional<OrderEntity> findByOrderID(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }

    public void writeDailySummaryToFile(String format, String directoryPath) throws IOException {
        Timestamp startOfDay = Timestamp.valueOf(java.time.LocalDate.now().atStartOfDay());
        List<OrderEntity> todaysOrders = orderRepository.findByCreatedAtAfter(startOfDay);

        int orderCount = todaysOrders.size();
        BigDecimal totalRevenue = todaysOrders.stream()
                .map(OrderEntity::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String fileName = directoryPath + "/daily-summary-" + java.time.LocalDate.now() + "." + format;
        if ("csv".equalsIgnoreCase(format)) {
            try (var writer = new java.io.FileWriter(fileName)) {
                writer.write("date,orderCount,totalRevenue\n");
                writer.write(java.time.LocalDate.now() + "," + orderCount + "," + totalRevenue + "\n");
            }
        } else if ("json".equalsIgnoreCase(format)) {
            String json = String.format("{\"date\":\"%s\",\"orderCount\":%d,\"totalRevenue\":%s}",
                    java.time.LocalDate.now(), orderCount, totalRevenue);
            try (var writer = new java.io.FileWriter(fileName)) {
                writer.write(json);
            }
        }
    }
}
