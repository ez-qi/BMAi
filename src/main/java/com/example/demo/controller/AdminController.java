package com.example.demo.controller;

import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 管理员专属控制器：处理用户管理、登录日志等管理员操作
 */
@Controller
@RequestMapping("/admin") // 统一前缀 /admin
public class AdminController {

    // 注入用户Mapper（查询所有用户）
    @Autowired
    private UserMapper userMapper;
    // 注入登录日志Mapper（查询所有登录日志）
    @Autowired
    private LoginLogMapper loginLogMapper;

    /**
     * 1. 用户管理页面（/admin/user）
     */
    @GetMapping("/user")
    public String userManagement(Model model, HttpSession session) {
        // 1. 二次校验管理员角色（兜底）
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"admin".equals(loginUser.getRole().trim())) {
            return "redirect:/login?msg=仅管理员可访问用户管理！";
        }

        // 2. 查询所有用户（传给页面渲染）
        List<User> userList = userMapper.findAll(); // 需确保UserMapper有findAll方法
        model.addAttribute("userList", userList);

        // 3. 返回用户管理模板（对应templates/admin/user.html）
        return "admin/user";
    }

    /**
     * 2. 登录日志页面（/admin/log）
     */
    @GetMapping("/log")
    public String loginLog(Model model, HttpSession session) {
        // 1. 二次校验管理员角色
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"admin".equals(loginUser.getRole().trim())) {
            return "redirect:/login?msg=仅管理员可访问登录日志！";
        }

        // 2. 查询所有登录日志（传给页面渲染）
        List<LoginLog> logList = loginLogMapper.findAll(); // 需确保LoginLogMapper有findAll方法
        model.addAttribute("logList", logList);

        // 3. 返回登录日志模板（对应templates/admin/log.html）
        return "admin/log";
    }
}