package com.ecommerce.order.dto;

import com.ecommerce.order.model.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(Long orderId, String userId, OrderStatus status,
        List<OrderItemDTO> items, BigDecimal totalAmount, LocalDateTime createdAt) {}
