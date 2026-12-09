package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.dto.UserRequest;
import com.ecommerce.ecom.dto.UserResponse;
import com.ecommerce.ecom.entity.User;
import com.ecommerce.ecom.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest request) {
        User saved = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) throws Throwable {
        return toResponse(userService.getById(id));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
