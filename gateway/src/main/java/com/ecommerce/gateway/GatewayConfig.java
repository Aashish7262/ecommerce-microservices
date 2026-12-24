package com.ecommerce.gateway;

import java.util.Set;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {
    @Bean
    RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    @Bean
    KeyResolver clientKey() {
        return exchange -> Mono.justOrEmpty(exchange.getRequest().getRemoteAddress())
                .map(address -> address.getAddress().getHostAddress());
    }

    @Bean
    RouteLocator productRoutes(RouteLocatorBuilder builder, RedisRateLimiter limiter, KeyResolver key) {
        // Count one client request and one final breaker outcome, even when GET is retried.
        return builder.routes()
                .route("product-service", route -> route.path("/api/products/**")
                        .filters(filters -> filters
                                .requestRateLimiter(rate -> rate.setRateLimiter(limiter).setKeyResolver(key))
                                .circuitBreaker(cb -> cb.setName("ecomBreaker")
                                        .setFallbackUri("forward:/fallback/products")
                                        .setStatusCodes(Set.of("500", "502", "503", "504")))
                                .retry(retry -> retry.setMethods(HttpMethod.GET).setRetries(10)))
                        .uri("lb://PRODUCT-SERVICE"))
                .build();
    }
}