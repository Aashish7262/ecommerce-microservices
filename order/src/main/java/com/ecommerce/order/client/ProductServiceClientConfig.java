package com.ecommerce.order.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;


@Configuration
public class ProductServiceClientConfig {
    private ProductServiceClient ProductServiceClient;

    @Bean
    ProductServiceClient productServiceClient(RestClient.Builder restClient){
        RestClient restClient1 = restClient.clone().baseUrl("http://product-service").build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient1);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(ProductServiceClient.class);
    }

}
