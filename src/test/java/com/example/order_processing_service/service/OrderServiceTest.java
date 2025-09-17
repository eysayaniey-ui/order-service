package com.example.order_processing_service.service;
import com.example.order_processing_service.dtos.OrderDto;
import com.example.order_processing_service.entity.OrderEntity;
import com.example.order_processing_service.external.impl.InventoryServiceImpl;
import com.example.order_processing_service.external.impl.PricingServiceImpl;
import com.example.order_processing_service.messaging.KafkaPublisher;
import com.example.order_processing_service.repository.OrderRepository;
import com.example.order_processing_service.services.impl.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private InventoryServiceImpl inventoryService;
    @Mock
    private PricingServiceImpl pricingService;
    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateOrder() {
        OrderDto dto = mock(OrderDto.class);
        OrderDto.Item item = mock(OrderDto.Item.class);
        when(dto.getItemList()).thenReturn(java.util.List.of(item));
        when(item.getSku()).thenReturn("SKU123");
        when(item.getNewStock()).thenReturn(2);
        when(inventoryService.getAvailableStockByItemId("SKU123")).thenReturn(5);
        when(pricingService.getFinalPriceByItemId("SKU123")).thenReturn(BigDecimal.TEN);

        OrderEntity entity = new OrderEntity();
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(entity);
    }

    @Test
    void testCreateOrderInsufficientInventory() {
        OrderDto dto = mock(OrderDto.class);
        OrderDto.Item item = mock(OrderDto.Item.class);
        when(dto.getItemList()).thenReturn(java.util.List.of(item));
        when(item.getSku()).thenReturn("SKU123");
        when(item.getNewStock()).thenReturn(10);
        when(inventoryService.getAvailableStockByItemId("SKU123")).thenReturn(5);
        assertThrows(NullPointerException.class, () -> orderService.createOrder(dto));
    }
}
