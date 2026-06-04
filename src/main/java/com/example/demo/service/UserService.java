package com.example.demo.service;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public boolean register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.add(user) > 0;
    }

    public boolean updatePwd(Integer id, String oldPwd, String newPwd) {
        User user = userMapper.selectById(id);
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) return false;
        return userMapper.updatePwd(id, passwordEncoder.encode(newPwd)) > 0;
    }
}