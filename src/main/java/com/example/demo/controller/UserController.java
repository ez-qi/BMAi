package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // 注册（增加验证码校验）
    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String repassword,  // 新增
            @RequestParam String email,       // 新增
            @RequestParam String captcha,
            HttpSession session,
            RedirectAttributes attributes) {

        // 1. 校验验证码
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            attributes.addFlashAttribute("msg", "验证码错误");
            return "redirect:/register";
        }

        // 2. 校验两次密码一致
        if (!password.equals(repassword)) {
            attributes.addFlashAttribute("msg", "两次密码不一致");
            return "redirect:/register";
        }

        // 3. 执行注册（把邮箱也存进去）
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email); // 把邮箱存入用户对象

        boolean ok = userService.register(user);
        if (ok) {
            attributes.addFlashAttribute("msg", "注册成功，请登录");
            return "redirect:/login";
        } else {
            attributes.addFlashAttribute("msg", "用户名已存在");
            return "redirect:/register";
        }
    }

    // 登录（增加验证码校验）
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String captcha, // 验证码参数
                        HttpSession session,
                        RedirectAttributes attributes) {
        // 1. 获取Session中的验证码
        String sessionCaptcha = (String) session.getAttribute("captcha");
        // 2. 校验验证码（忽略大小写）
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            attributes.addFlashAttribute("msg", "验证码错误");
            return "redirect:/login";
        }
        // 3. 校验通过，执行登录逻辑
        User user = userService.login(username, password);
        if (user != null) {
            session.setAttribute("loginUser", user);
            // 登录成功后清除验证码（避免重复使用）
            session.removeAttribute("captcha");
            return "redirect:/index";
        } else {
            attributes.addFlashAttribute("msg", "账号或密码错误");
            return "redirect:/login";
        }
    }
}