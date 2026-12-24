package com.ecommerce.product.services;

import com.ecommerce.product.repositories.ProductRepository;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    public Object createProduct(ProductResponse productResponse) {
          Product product = new Product();
          updateProductFromRequest(product,productResponse);
        Product savedProduct =productRepository.save(product);
        return maptoProductResponse(savedProduct);
    }
    private void updateProductFromRequest(Product product,ProductResponse productResponse){
        product.setDescription(productResponse.getDescription());
        product.setImageUrl(productResponse.getImageUrl());
        product.setName(productResponse.getName());
        product.setStockQuantity(productResponse.getStockQuantity());
        product.setPrice(productResponse.getPrice());
        product.setCategory(productResponse.getCategory());


    }
    private ProductResponse maptoProductResponse(Product savedProduct){
       ProductResponse productResponse = new ProductResponse();
        productResponse.setId(savedProduct.getId());
        productResponse.setDescription(savedProduct.getDescription());
        productResponse.setImageUrl(savedProduct.getImageUrl());
        productResponse.setName(savedProduct.getName());
        productResponse.setActive(savedProduct.getActive());
        productResponse.setStockQuantity(savedProduct.getStockQuantity());
        productResponse.setPrice(savedProduct.getPrice());
        productResponse.setCategory(savedProduct.getCategory());
        return productResponse;
    }

    public Optional<ProductResponse> updateproduct(Long id, ProductResponse productResponse) {
        return productRepository.findById(id).map(existing -> {
            updateProductFromRequest(existing, productResponse);
            Product saved = productRepository.save(existing);
            return maptoProductResponse(saved);
        });
    }

    public List<ProductResponse> getAllproducts() {
        return productRepository.findByActiveTrue().stream().
                map(this::maptoProductResponse).collect(Collectors.toList());
    }

    public Boolean deleteProduct(Long id) {
        return productRepository.findById(id).map(exisiting->{
            exisiting.setActive(false);
            productRepository.save(exisiting);
            return true;
        }).orElse( false);


    }



    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword).stream().map(
                this::maptoProductResponse
        ).collect(Collectors.toList());
    }

    public Optional<ProductResponse> getProductByid(String id) {
           return productRepository.findByIdAndActiveTrue(Long.valueOf(id)).map(this::maptoProductResponse);
    }
}
