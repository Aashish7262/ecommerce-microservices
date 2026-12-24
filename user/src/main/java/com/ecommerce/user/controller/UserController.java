package com.ecommerce.user.controller;

import com.ecommerce.user.service.UserService;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    @GetMapping
    public ResponseEntity<List<UserResponse>> getallUsers(){
      return  new ResponseEntity<>(userService.fetchAllUsers(), HttpStatus.OK);
    }
    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody UserRequest userRequest){
        userService.createUser(userRequest);
        return  new  ResponseEntity<>("Success",HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id){
        return userService.getUser(id).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
    }
    @PutMapping("/{id}")
    public ResponseEntity<String> updateuser(@PathVariable String id , @RequestBody UserRequest userRequest){
         boolean isvalid = userService.updateUser(id,userRequest);
         if(isvalid){
             return new ResponseEntity<>("updates Successfully",HttpStatus.OK);
         }
         else{
             return ResponseEntity.notFound().build();
         }
    }
}
