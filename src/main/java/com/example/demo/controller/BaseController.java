package com.example.demo.controller;

import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.service.UserService;
import com.example.demo.util.UserUtil;
import com.google.code.kaptcha.Producer;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.LocalDateTime;

@Controller
public class BaseController {

    @Autowired
    private UserService userService;
    @Autowired
    private LoginLogMapper loginLogMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Resource
    private Producer kaptchaProducer;

    // ==================== 页面跳转 ====================

    @GetMapping("/")
    public String root(HttpSession session) {
        return UserUtil.getLoginUser(session) != null ? "redirect:/index" : "redirect:/login";
    }

    @GetMapping("/index")
    public String index(HttpSession session) {
        return UserUtil.getLoginUser(session) != null ? "redirect:/book/list" : "redirect:/login";
    }
    @GetMapping("/hello")
    public String hello() {
        return "hello";
    }
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    // ==================== 登录/登出/注册 ====================

    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String captcha,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        HttpSession session = request.getSession();

        // 校验验证码
        String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误！");
            return "redirect:/login";
        }

        // 校验用户
        User user = userService.findByUsername(username);
        if (user == null) {
            redirectAttributes.addFlashAttribute("msg", "用户名不存在！");
            return "redirect:/login";
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            redirectAttributes.addFlashAttribute("msg", "密码错误！");
            return "redirect:/login";
        }
        if (user.getStatus() != 1) {
            redirectAttributes.addFlashAttribute("msg", "账号已被禁用！");
            return "redirect:/login";
        }

        // 登录成功
        session.setAttribute("loginUser", user);
        session.removeAttribute("KAPTCHA_SESSION_KEY");

        // 记录登录日志
        LoginLog log = new LoginLog();
        log.setUsername(username);
        log.setIp(getClientIp(request));
        log.setLoginTime(LocalDateTime.now());
        loginLogMapper.add(log);

        return "redirect:/book/list";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loginUser");
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/register")
    public String doRegister(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String repassword,
            @RequestParam String email,
            @RequestParam String captcha,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        // 校验验证码
        String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误！");
            return "redirect:/register";
        }

        // 校验密码
        if (!password.equals(repassword)) {
            redirectAttributes.addFlashAttribute("msg", "两次密码不一致！");
            return "redirect:/register";
        }
        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("msg", "密码长度不能少于6位！");
            return "redirect:/register";
        }

        // 校验用户名
        if (userService.findByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("msg", "用户名已存在！");
            return "redirect:/register";
        }

        // 注册
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);

        if (userService.register(user)) {
            redirectAttributes.addFlashAttribute("msg", "注册成功，请登录！");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("msg", "注册失败，请重试！");
            return "redirect:/register";
        }
    }

    // ==================== 验证码 ====================

    @GetMapping("/captcha")
    public void generateCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setDateHeader("Expires", 0);
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setContentType("image/jpeg");

        String captchaText = kaptchaProducer.createText();
        request.getSession().setAttribute("KAPTCHA_SESSION_KEY", captchaText);

        BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
        ImageIO.write(captchaImage, "jpg", response.getOutputStream());
    }

    // ==================== 个人中心 ====================

    @GetMapping("/user/info")
    public String userInfo() {
        return "user/info";
    }

    @GetMapping("/user/pwd")
    public String userPwd() {
        return "user/pwd";
    }

    @PostMapping("/user/pwd")
    public String updatePwd(
            @RequestParam String oldPwd,
            @RequestParam String newPwd,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        User user = UserUtil.getLoginUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        if (userService.updatePwd(user.getId(), oldPwd, newPwd)) {
            redirectAttributes.addFlashAttribute("msg", "密码修改成功，请重新登录！");
            session.invalidate();
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("msg", "原密码错误！");
            return "redirect:/user/pwd";
        }
    }

    // ==================== 工具方法 ====================

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0];
        }
        return ip;
    }
}