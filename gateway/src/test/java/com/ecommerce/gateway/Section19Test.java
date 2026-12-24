package com.ecommerce.gateway;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ratelimit.RateLimiter;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.server.WebHandler;
import reactor.core.publisher.Mono;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
    "spring.config.location=file:../configserver/src/main/resources/config/gateway.yml",
    "spring.cloud.config.enabled=false", "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false", "management.tracing.enabled=false",
    "logging.level.org.springframework.cloud.gateway=WARN"
})
@Import(Section19Test.Backend.class)
class Section19Test {
    static final AtomicInteger calls = new AtomicInteger();
    @MockitoSpyBean(name = "redisRateLimiter") RedisRateLimiter limiter;
    @TestConfiguration
    static class Backend {
        @Bean
        FakeProduct stubBackend() { return new FakeProduct(); }
    }

    static class FakeProduct implements GlobalFilter, Ordered {
        public int getOrder() { return 9999; }

        public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange,
                org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
            calls.incrementAndGet();
            exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            return Mono.empty();
        }
    }

    @Test
    void productRoute(@Autowired org.springframework.context.ApplicationContext context) {
        var handler = context.getBean("webHandler", WebHandler.class);
        for (boolean allowed : new boolean[]{false, true}) {
            doReturn(Mono.just(new RateLimiter.Response(allowed, Map.of())))
                    .when(limiter).isAllowed(anyString(), anyString());
            var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/products/simulate")
                    .remoteAddress(new InetSocketAddress("127.0.0.1", 12345)));
            handler.handle(exchange).block(java.time.Duration.ofSeconds(10));
            assertEquals(allowed ? 503 : 429, exchange.getResponse().getStatusCode().value());
            assertEquals(allowed ? 11 : 0, calls.get());
        }
    }
}