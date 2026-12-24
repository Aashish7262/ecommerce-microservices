package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.dto.ProductResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductLookup {
    private final ProductServiceClient client;

    @CircuitBreaker(name = "productService", fallbackMethod = "productFallback")
    @Retry(name = "retryBreaker")
    public ProductResponse getProduct(String id) {
        log.info("Looking up product {}", id);
        return client.getProductDetails(id);
    }

    public ProductResponse productFallback(String id, Exception failure) {
        if (failure instanceof HttpClientErrorException error) {
            throw new ResponseStatusException(error.getStatusCode(), "Product lookup rejected", error);
        }
        log.warn("Product lookup unavailable for {} ({})", id, failure.getClass().getSimpleName());
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Cannot verify stock. Cart unchanged.", failure);
    }
}