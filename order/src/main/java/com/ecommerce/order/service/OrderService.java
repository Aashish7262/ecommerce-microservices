package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.event.TransactionalEventListener;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.model.OrderStatus;
import com.ecommerce.order.repositories.OrderRepository;
import com.ecommerce.order.dto.OrderItemDTO;
import com.ecommerce.order.dto.OrderResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {
    private final CardService cardService;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher events;
    private final StreamBridge streamBridge;

    // Send notifications only after the order and cart transaction commits.
    @TransactionalEventListener
    public void notifyOrderCreated(OrderCreatedEvent event) {
        try {
            if (!streamBridge.send("createOrder-out-0", event)) {
                log.error("Notification rejected for committed order {}", event.orderId());
            }
        } catch (RuntimeException ex) {
            log.error("Notification failed for committed order {}", event.orderId(), ex);
        }
    }

    @Transactional
   public Optional<OrderResponse> createOrder(String userId){
             List<CartItem> cartItem =   cardService.getCart(userId);
             if(cartItem.isEmpty()){
               return Optional.empty();
             }
       BigDecimal totalprice = cartItem.stream().map(
               item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
       ).reduce(BigDecimal.ZERO,BigDecimal::add);

       Order order = new Order();
       order.setUserId(userId);
       order.setStatus(OrderStatus.CONFIRMED);
       order.setTotalAmount(totalprice);
       List<OrderItem> orderItems = cartItem.stream().map(item
               -> new OrderItem(null,item.getProductId(),item.getQuantity(),item.getPrice(),order))
               .toList();
       order.setItems(orderItems);
       Order saved = orderRepository.save(order);
       cardService.clearcart(userId);
       OrderResponse response = mapToOrderResponse(saved);
       events.publishEvent(new OrderCreatedEvent(saved.getId(), saved.getUserId(), saved.getStatus(),
               response.getItems(), saved.getTotalAmount(), saved.getCreatedAt()));
       return Optional.of(response);
   }
    private OrderResponse mapToOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getItems().stream()
                        .map(orderItem -> new OrderItemDTO(
                                orderItem.getId(),
                                orderItem.getProductId(),
                                orderItem.getQuantity(),
                                orderItem.getPrice(),
                                orderItem.getPrice().multiply(
                                        new BigDecimal(orderItem.getQuantity())
                                )
                        ))
                        .toList(),
                order.getCreatedAt()
        );
    }
}
