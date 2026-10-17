package com.productivity.backend.service;

import com.productivity.backend.model.User;
import com.productivity.backend.repository.UserRepository;
import com.productivity.backend.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public String registerUser(User user) {
    	
    	if(user.getUsername()==null || user.getUsername().isBlank() ||
    			user.getEmail()==null || user.getEmail().isBlank()|| 
    			user.getPassword()==null || user.getPassword().isBlank()) {
    		return "All fields are required";
    	}
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser.isPresent()) {
            return "User already exists";
        }

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return "User registered successfully";
    }

    @Override
    public String loginUser(User user) {

        Optional<User> existingUser =
                userRepository.findByEmail(user.getEmail());

        if (existingUser.isPresent()) {

            String storedHashedPassword =
                    existingUser.get().getPassword();

//passwordEncoder do hashing using bcrypt and add salt this bcrypt is slow algo 
//so that hacker cannot do brute fastly 
            if (passwordEncoder.matches(
                    user.getPassword(),
                    storedHashedPassword)) {

                // Generate JWT token
                return jwtUtil.generateToken(
                        existingUser.get().getEmail()
                );
            }
        }

        return null; // login failed
    }
}
