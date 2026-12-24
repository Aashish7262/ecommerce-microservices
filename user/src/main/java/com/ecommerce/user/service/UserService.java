package com.ecommerce.user.service;


import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.AddressDTO;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.model.Address;
import com.ecommerce.user.model.User;
import com.ecommerce.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserService {
       private final UserRepository userRepository;
        public List<UserResponse> fetchAllUsers(){
            return userRepository.findAll().stream().map(this::mapToUserResponse).collect(Collectors.toList());
        }
    public void createUser(UserRequest userRequest){
        User user = new User();
        updateuserFromRequest(user,userRequest);
        userRepository.save(user);

    }
    public Optional<UserResponse> getUser(String id){
         return userRepository.findById(id).map(this::mapToUserResponse);
    }

    public boolean updateUser(String id, UserRequest UpdateUser){
            return userRepository.findById(id).
                    map(existinguser -> {
                        updateuserFromRequest(existinguser,UpdateUser);
                        userRepository.save(existinguser);
                        return true;
                    }).orElse( false);
    }
    private void  updateuserFromRequest(User user, UserRequest userRequest){
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setEmail(userRequest.getEmail());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        if(userRequest.getAddress()!=null){
            Address address = new Address();
            address.setStreet(userRequest.getAddress().getStreet());
            address.setCity(userRequest.getAddress().getCity());
            address.setCountry(userRequest.getAddress().getCountry());
            address.setState(userRequest.getAddress().getState());
            address.setZipcode(userRequest.getAddress().getZipcode());
            user.setAddress(address);
        }
    }
    private UserResponse mapToUserResponse(User user){
            UserResponse response = new UserResponse();
            response.setId(user.getId());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            response.setPhoneNumber(user.getPhoneNumber());
            if(user.getAddress()!=null){
                AddressDTO address = new AddressDTO();
                address.setStreet(user.getAddress().getStreet());
                address.setCity(user.getAddress().getCity());
                address.setCountry(user.getAddress().getCountry());
                address.setState(user.getAddress().getState());
                address.setZipcode(user.getAddress().getZipcode());
                response.setAddress(address);
            }
            return response;
    }
}
