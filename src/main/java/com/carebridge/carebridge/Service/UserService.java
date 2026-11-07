package com.carebridge.carebridge.Service;

import com.carebridge.carebridge.Dto.UserSignupRequest;
import com.carebridge.carebridge.Repository.UserRepo;
import com.carebridge.carebridge.entity.UserDetails;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Transactional
    public UserDetails saveUserDetails(UserSignupRequest userDetails) {
        try {
            UserDetails userDetails1 = new UserDetails();
            userDetails1.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            userDetails1.setEmail(userDetails.getEmail());
            userDetails1.setRole(userDetails.getRole());
            return userRepo.save(userDetails1);
        }catch (Exception e){
            throw new RuntimeException("Error while saving user details");
        }
    }

}
