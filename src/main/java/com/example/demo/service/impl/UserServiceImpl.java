package com.example.demo.service.impl;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    // 内存存储用户（重启消失）
    private static final Map<String, User> userMap = new HashMap<>();

    @Override
    public boolean register(User user) {
        if (userMap.containsKey(user.getUsername())) {
            return false; // 已存在
        }
        userMap.put(user.getUsername(), user);
        return true;
    }

    @Override
    public User login(String username, String password) {
        User user = userMap.get(username);
        if (user == null) return null;
        if (user.getPassword().equals(password)) return user;
        return null;
    }
}