package com.productivity.backend.controller;

import com.productivity.backend.model.User;
import com.productivity.backend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService; // ✅ Use interface, not the repo directly

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody User user, BindingResult result) {
    	
    	if(result.hasErrors()) {
    		FieldError error = result.getFieldError();
    		System.out.println("coming here");
    		return ResponseEntity.badRequest().body(error.getDefaultMessage());
    	}
        String response = userService.registerUser(user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody User user
    ) {

        String token =userService.loginUser(user);

        if (token != null) {
            return ResponseEntity.ok(token);
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }
}
