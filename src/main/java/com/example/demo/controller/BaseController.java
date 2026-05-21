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

/**
 * 核心控制器：处理登录、注册、验证码、首页等所有页面/接口请求
 */
@Controller
public class BaseController {

    // ========== 依赖注入 ==========
    @Autowired
    private UserService userService; // 用户业务逻辑
    @Autowired
    private LoginLogMapper loginLogMapper; // 登录日志Mapper
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Resource
    private Producer kaptchaProducer; // 验证码生成器（Kaptcha）

    // ========== 登录相关 ==========
    /**
     * 1. 跳转到登录页面（GET请求）
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // 对应templates/login.html
    }

    /**
     * 2. 处理登录表单提交（POST请求）
     */
    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username, // 表单提交的用户名
            @RequestParam String password, // 表单提交的密码
            @RequestParam String captcha,  // 表单提交的验证码
            HttpServletRequest request,
            RedirectAttributes redirectAttributes // 用于重定向传参（提示信息）
    ) {
        HttpSession session = request.getSession();
        try {
            // 步骤1：校验验证码（核心！必须与生成验证码的Session Key一致）
            String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
            // 验证码为空/不匹配 → 提示错误并返回登录页
            if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
                redirectAttributes.addFlashAttribute("msg", "验证码错误！");
                return "redirect:/login";
            }

            // 步骤2：根据用户名查询用户
            User user = userService.findByUsername(username);
            if (user == null) {
                redirectAttributes.addFlashAttribute("msg", "用户名不存在！");
                return "redirect:/login";
            }

            // 步骤3：校验密码（BCrypt匹配明文和加密密码）
            if (!passwordEncoder.matches(password, user.getPassword())) {
                redirectAttributes.addFlashAttribute("msg", "密码错误！");
                return "redirect:/login";
            }

            // 步骤4：校验账号状态（1=启用，0=禁用）
            if (user.getStatus() != 1) {
                redirectAttributes.addFlashAttribute("msg", "账号已被禁用，请联系管理员！");
                return "redirect:/login";
            }

            // 步骤5：登录成功 → 存入Session（拦截器/页面需读取）
            session.setAttribute("loginUser", user); // 存入完整用户信息（含role）
            session.removeAttribute("KAPTCHA_SESSION_KEY"); // 验证码一次性使用，清空

            // 步骤6：记录登录日志
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(username);
            loginLog.setIp(request.getRemoteAddr()); // 获取登录IP
            loginLog.setLoginTime(LocalDateTime.now()); // 登录时间
            loginLogMapper.add(loginLog); // 插入日志到数据库

            // 步骤7：根据角色跳转（管理员/普通用户）
            if ("admin".equals(user.getRole().trim())) { // 增加trim()避免空格问题
                return "redirect:/admin/index";
            } else {
                return "redirect:/index";
            }

        } catch (Exception e) {
            // 异常兜底：提示系统错误
            redirectAttributes.addFlashAttribute("msg", "登录失败：" + e.getMessage());
            return "redirect:/login";
        }
    }

    // ========== 验证码相关 ==========
    /**
     * 3. 生成验证码图片（GET请求）
     * 核心：验证码文本存入Session的Key为「KAPTCHA_SESSION_KEY」，与登录校验的Key完全一致
     */
    @GetMapping("/captcha")
    public void generateCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 步骤1：设置响应头（禁止缓存，确保验证码每次刷新）
        response.setDateHeader("Expires", 0);
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.addHeader("Cache-Control", "post-check=0, pre-check=0");
        response.setHeader("Pragma", "no-cache");
        response.setContentType("image/jpeg");

        // 步骤2：生成验证码文本（Kaptcha工具类）
        String captchaText = kaptchaProducer.createText();

        // 步骤3：将验证码文本存入Session → Key必须是「KAPTCHA_SESSION_KEY」
        HttpSession session = request.getSession();
        session.setAttribute("KAPTCHA_SESSION_KEY", captchaText);

        // 步骤4：生成验证码图片并输出到响应
        BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
        ImageIO.write(captchaImage, "jpg", response.getOutputStream());
    }

    // ========== 退出登录 ==========
    /**
     * 4. 退出登录（GET请求）
     */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        // 销毁Session中的登录信息
        HttpSession session = request.getSession();
        session.removeAttribute("loginUser");
        session.invalidate(); // 销毁整个Session
        return "redirect:/login"; // 跳回登录页
    }

    // ========== 页面跳转 ==========
    /**
     * 5. 首页（需登录才能访问）
     */
    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login"; // 未登录跳登录页
        }
        model.addAttribute("user", loginUser); // 给页面传用户信息
        return "index"; // 对应templates/index.html
    }

    /**
     * 6. 管理员首页（需admin角色）
     */
    @GetMapping("/admin/index")
    public String adminIndex(Model model, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"admin".equals(loginUser.getRole())) {
            return "redirect:/login"; // 非管理员跳登录页
        }
        model.addAttribute("user", loginUser);
        // 修复点：从 "admin/index" 改为 "index"，指向统一的首页模板
        return "index";
    }
}