package com.ecommerce.order.controller;

import com.ecommerce.order.service.CardService;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.model.CartItem;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CardController {
    private final CardService cartService;
    @PostMapping
    public ResponseEntity<String> addTocart(@RequestHeader("X-User-ID") String userId, @RequestBody CartItemRequest request){

        if(!cartService.addTocart(userId,request)){
            return ResponseEntity.badRequest().body("Product ID and a positive quantity are required");
        }
         return  ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @DeleteMapping("/items/{product_id}")
    public ResponseEntity<Void> removeFromcart(
            @RequestHeader("X-User-ID") String userId,
            @PathVariable("product_id") Long productId) {

        Boolean deleted = cartService.deleteItemFromcart(userId, productId);

        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getCart(@RequestHeader("X-User-ID") String userId){
        return ResponseEntity.ok(cartService.getCart(userId));
    }
}
