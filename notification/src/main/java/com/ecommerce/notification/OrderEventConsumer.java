package com.ecommerce.notification;

import com.ecommerce.notification.payload.OrderCreatedEvent;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @Bean
    public Consumer<OrderCreatedEvent> orderCreated() {
        return event -> log.info("Order notification: orderId={}, userId={}, status={}, total={}",
                event.orderId(), event.userId(), event.status(), event.totalAmount());
    }
}
