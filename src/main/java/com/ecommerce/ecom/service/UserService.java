package com.ecommerce.ecom.service;

import com.ecommerce.ecom.dto.UserRequest;
import com.ecommerce.ecom.dto.UserResponse;
import com.ecommerce.ecom.entity.User;
import com.ecommerce.ecom.exception.DuplicateResourceException;
import com.ecommerce.ecom.exception.ResourceNotFoundException;
import com.ecommerce.ecom.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User create(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }
        String hash = passwordEncoder.encode(request.getPassword());
        return userRepository.save(new User(request.getName(), request.getEmail(), hash));
    }

    public User getById(Long id) throws Throwable {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }



}