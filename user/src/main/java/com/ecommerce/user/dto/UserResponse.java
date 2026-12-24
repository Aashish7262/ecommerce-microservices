package com.ecommerce.user.dto;

import com.ecommerce.user.model.UserRole;
import lombok.Data;

@Data
public class UserResponse {
    private String id;
    private String FirstName;
    private String LastName;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private AddressDTO address;
}
