package com.productivity.backend.service;

import com.productivity.backend.model.User;

public interface UserService {
    String registerUser(User user);
    String loginUser(User user);
}
