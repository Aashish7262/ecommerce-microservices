package com.ecommerce.order;

import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.controller.MessageController;
import com.ecommerce.order.service.ProductLookup;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot.ratelimiter.autoconfigure.RateLimiterAutoConfiguration;
import io.github.resilience4j.springboot.retry.autoconfigure.RetryAutoConfiguration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class Section19Test {
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class Aspects {}

    @Test
    void retriesThenOpensAndLimitsMessages() {
        AtomicInteger calls = new AtomicInteger();
        new ApplicationContextRunner()
            .withPropertyValues("spring.config.location=file:../configserver/src/main/resources/config/order-service.yml",
                    "spring.cloud.config.enabled=false",
                    "resilience4j.retry.instances.retryBreaker.waitDuration=1ms")
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withConfiguration(AutoConfigurations.of(CircuitBreakerAutoConfiguration.class,
                    RateLimiterAutoConfiguration.class, RetryAutoConfiguration.class))
            .withUserConfiguration(Aspects.class, MessageController.class, ProductLookup.class)
            .withBean(ProductServiceClient.class, () -> id -> {
                calls.incrementAndGet();
                throw new ResourceAccessException("simulated outage");
            })
            .run(ctx -> {
                var lookup = ctx.getBean(ProductLookup.class);
                for (int i = 0; i < 6; i++) {
                    var ex = assertThrows(ResponseStatusException.class, () -> lookup.getProduct("1"));
                    assertEquals(503, ex.getStatusCode().value());
                }
                assertEquals(25, calls.get());
                assertEquals("OPEN", ctx.getBean(CircuitBreakerRegistry.class)
                        .circuitBreaker("productService").getState().name());
                var messages = ctx.getBean(MessageController.class);
                assertEquals("Hello from Order Service", messages.getMessage());
                assertEquals("Hello from Order Service", messages.getMessage());
                assertEquals("Hello Fallback", messages.getMessage());
            });
    }
}