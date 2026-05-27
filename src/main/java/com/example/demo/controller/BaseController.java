package com.example.demo.controller;

import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.service.UserService;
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

    // ==================== 登录相关 ====================

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String captcha,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        HttpSession session = request.getSession();

        try {
            // 校验验证码
            String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
            if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
                redirectAttributes.addFlashAttribute("msg", "验证码错误！");
                return "redirect:/login";
            }

            // 查询用户
            User user = userService.findByUsername(username);
            if (user == null) {
                redirectAttributes.addFlashAttribute("msg", "用户名不存在！");
                return "redirect:/login";
            }

            // 校验密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                redirectAttributes.addFlashAttribute("msg", "密码错误！");
                return "redirect:/login";
            }

            // 校验状态
            if (user.getStatus() != 1) {
                redirectAttributes.addFlashAttribute("msg", "账号已被禁用，请联系管理员！");
                return "redirect:/login";
            }

            // 登录成功，存入 Session
            session.setAttribute("loginUser", user);
            session.removeAttribute("KAPTCHA_SESSION_KEY");

            // 记录登录日志
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(username);
            loginLog.setIp(request.getRemoteAddr());
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogMapper.add(loginLog);

            // 根据角色跳转
            return "admin".equals(user.getRole().trim().toLowerCase())
                    ? "redirect:/admin/index"
                    : "redirect:/index";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("msg", "登录失败：" + e.getMessage());
            return "redirect:/login";
        }
    }

    // ==================== 注册相关 ====================

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String repassword,
            @RequestParam String email,
            @RequestParam String captcha,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // 校验验证码
        String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误！");
            return "redirect:/register";
        }

        // 校验两次密码
        if (!password.equals(repassword)) {
            redirectAttributes.addFlashAttribute("msg", "两次密码不一致！");
            return "redirect:/register";
        }

        // 检查用户名
        if (userService.findByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("msg", "用户名已存在！");
            return "redirect:/register";
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);

        if (userService.register(user)) {
            session.removeAttribute("KAPTCHA_SESSION_KEY");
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
        response.addHeader("Cache-Control", "post-check=0, pre-check=0");
        response.setHeader("Pragma", "no-cache");
        response.setContentType("image/jpeg");

        String captchaText = kaptchaProducer.createText();
        HttpSession session = request.getSession();
        session.setAttribute("KAPTCHA_SESSION_KEY", captchaText);

        BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
        ImageIO.write(captchaImage, "jpg", response.getOutputStream());
    }

    // ==================== 退出登录 ====================

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession();
        session.removeAttribute("loginUser");
        session.invalidate();
        return "redirect:/login";
    }

    // ==================== 页面跳转 ====================

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loginUser);
        return "index";
    }

    @GetMapping("/admin/index")
    public String adminIndex(Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loginUser);
        return "index";  // 与普通用户共用首页模板
    }

    @GetMapping("/user/info")
    public String userInfo(HttpSession session) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        return "user/info";
    }

    @GetMapping("/user/pwd")
    public String pwdPage(HttpSession session) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        return "user/pwd";
    }

    @PostMapping("/user/pwd")
    public String doUpdatePwd(
            @RequestParam String oldPwd,
            @RequestParam String newPwd,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }

        boolean success = userService.updatePwd(loginUser.getId(), oldPwd, newPwd);
        if (success) {
            redirectAttributes.addFlashAttribute("msg", "密码修改成功，请重新登录！");
            session.invalidate();
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("msg", "原密码错误！");
            return "redirect:/user/pwd";
        }
    }
}