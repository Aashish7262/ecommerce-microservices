package com.ecommerce.notification.payload;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(Long orderId, String userId, String status,
        List<OrderItemDTO> items, BigDecimal totalAmount, LocalDateTime createdAt) {
    public record OrderItemDTO(Long id, Long productId, Integer quantity,
            BigDecimal price, BigDecimal subTotal) {}
}
