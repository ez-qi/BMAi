package com.example.demo.controller;

import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.util.UserUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 管理员专属控制器：拦截器已做权限校验，移除冗余的二次校验
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LoginLogMapper loginLogMapper;

    /**
     * 用户管理页面（/admin/user）
     */
    @GetMapping("/user")
    public String userManagement(Model model) {
        // 拦截器已校验管理员权限，直接查询用户列表
        List<User> userList = userMapper.findAll();
        model.addAttribute("userList", userList);
        return "admin/user";
    }

    /**
     * 登录日志页面（/admin/log）
     */
    @GetMapping("/log")
    public String loginLog(Model model) {
        // 拦截器已校验管理员权限，直接查询日志
        List<LoginLog> logList = loginLogMapper.findAll();
        model.addAttribute("logList", logList);
        return "admin/log";
    }

    // 示例：AdminController的log方法
    @GetMapping("/admin/log")
    public String loginLog(Model model, HttpSession session) {
        User loginUser = UserUtil.getLoginUser(session);
        model.addAttribute("user", loginUser); // 必须传递
        model.addAttribute("logList", loginLogMapper.findAll());
        return "admin/log";
    }

    // 示例：UserController的info方法
    @GetMapping("/user/info")
    public String toInfoPage(Model model, HttpSession session) {
        model.addAttribute("user", UserUtil.getLoginUser(session));
        return "user/info";
    }
}