package com.ecommerce.order.service;


import com.ecommerce.order.client.UserServiceClient;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.repositories.CartitemRespositoty;

import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.model.CartItem;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CardService {

    private final CartitemRespositoty cartitemRespositoty;
    private final ProductLookup productLookup;
    private final UserServiceClient userServiceClient;
    public Boolean addTocart(String userId, CartItemRequest request){

        UserResponse userResponse = userServiceClient.getUserDetails(userId);
        if(userResponse==null){
            return false;
        }
         if (request.getProductId() == null || request.getQuantity() == null || request.getQuantity() <= 0) {
             return false;
         }

        ProductResponse productResponse = productLookup.getProduct(String.valueOf(request.getProductId()));
         if(productResponse==null|| productResponse.getStockQuantity()< request.getQuantity()) return false;

         CartItem existingCartItem = cartitemRespositoty.findByUserIdAndProductId(userId, request.getProductId());
         if(existingCartItem!=null){

               existingCartItem.setQuantity(existingCartItem.getQuantity()+request.getQuantity());
             cartitemRespositoty.save(existingCartItem);
         }
         else{
             CartItem cartItem = new CartItem();
             cartItem.setUserId(userId);
             cartItem.setProductId(request.getProductId());
             cartItem.setQuantity(request.getQuantity());
             cartItem.setPrice(BigDecimal.valueOf(100));
             cartitemRespositoty.save(cartItem);

         }
         return true;
    }

    @Transactional
    public Boolean deleteItemFromcart(String userId, Long productId) {
        return cartitemRespositoty.deleteByUserIdAndProductId(userId, productId) > 0;
    }

    public List<CartItem> getCart(String userId) {
        return cartitemRespositoty.findByUserId(userId);
    }
    @Transactional
    public void clearcart(String userId) {
        cartitemRespositoty.deleteByUserId(userId);
    }
}
