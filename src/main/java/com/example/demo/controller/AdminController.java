package com.example.demo.controller;

import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginLogMapper loginLogMapper;

    @GetMapping("/user")
    public String userManagement(Model model) {
        List<User> userList = userMapper.findAll();
        model.addAttribute("userList", userList);
        return "admin/user";
    }

    @GetMapping("/log")
    public String loginLog(Model model) {
        List<LoginLog> logList = loginLogMapper.findAll();
        model.addAttribute("logList", logList);
        return "admin/log";
    }
}