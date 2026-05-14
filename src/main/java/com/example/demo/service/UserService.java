package com.example.demo.service;

import com.example.demo.entity.User;

public interface UserService {
    boolean register(User user);
    User login(String username, String password);
}