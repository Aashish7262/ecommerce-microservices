package com.ecommerce.order;

import com.ecommerce.order.dto.OrderCreatedEvent;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.repositories.OrderRepository;
import com.ecommerce.order.service.CardService;
import com.ecommerce.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationEventPublisher;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderNotificationTest {
    @Test
    void checkoutEmitsOneEventAndEmptyCartEmitsNone() {
        var cart = mock(CardService.class);
        var repo = mock(OrderRepository.class);
        var events = mock(ApplicationEventPublisher.class);
        var bridge = mock(StreamBridge.class);
        var service = new OrderService(cart, repo, events, bridge);
        assertTrue(service.createOrder("abc").isEmpty());
        verifyNoInteractions(events, bridge);
        CartItem item = new CartItem();
        item.setProductId(1L);
        item.setQuantity(2);
        item.setPrice(BigDecimal.TEN);
        when(cart.getCart("abc")).thenReturn(List.of(item));
        when(repo.save(any(Order.class))).thenAnswer(call -> {
            Order order = call.getArgument(0);
            order.setId(42L);
            return order;
        });
        assertTrue(service.createOrder("abc").isPresent());
        var capture = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(events).publishEvent(capture.capture());
        var event = capture.getValue();
        assertEquals(42L, event.orderId());
        assertEquals("abc", event.userId());
        assertEquals(BigDecimal.valueOf(20), event.totalAmount());
        assertEquals(1L, event.items().get(0).getProductId());
        verifyNoInteractions(bridge);
        when(bridge.send("createOrder-out-0", event)).thenReturn(true);
        service.notifyOrderCreated(event);
        verify(bridge).send("createOrder-out-0", event);
    }
}
