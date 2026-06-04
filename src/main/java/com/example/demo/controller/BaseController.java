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

    // 登录页面
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // 处理登录
    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String captcha,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        HttpSession session = request.getSession();
        try {
            // 1. 校验验证码
            String sessionCaptcha = (String) session.getAttribute("KAPTCHA_SESSION_KEY");
            if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
                redirectAttributes.addFlashAttribute("msg", "验证码错误！");
                return "redirect:/login";
            }

            // 2. 校验用户/密码/状态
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
                redirectAttributes.addFlashAttribute("msg", "账号已被禁用，请联系管理员！");
                return "redirect:/login";
            }

            // 3. 登录成功
            session.setAttribute("loginUser", user);
            session.removeAttribute("KAPTCHA_SESSION_KEY");

            // 4. 记录登录日志
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(username);
            loginLog.setIp(request.getRemoteAddr());
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogMapper.add(loginLog);

            // 5. 简化角色跳转（复用工具类）
            return UserUtil.isAdmin(session) ? "redirect:/admin/index" : "redirect:/index";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("msg", "登录失败：" + e.getMessage());
            return "redirect:/login";
        }
    }

    // 生成验证码
    @GetMapping("/captcha")
    public void generateCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setDateHeader("Expires", 0);
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.addHeader("Cache-Control", "post-check=0, pre-check=0");
        response.setHeader("Pragma", "no-cache");
        response.setContentType("image/jpeg");

        String captchaText = kaptchaProducer.createText();
        request.getSession().setAttribute("KAPTCHA_SESSION_KEY", captchaText);

        BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
        ImageIO.write(captchaImage, "jpg", response.getOutputStream());
    }

    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession();
        session.removeAttribute("loginUser");
        session.invalidate();
        return "redirect:/login";
    }

    // 首页
    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        User loginUser = UserUtil.getLoginUser(session);
        model.addAttribute("user", loginUser); // 必须传递
        return "index";
    }

    // 管理员首页
    @GetMapping("/admin/index")
    public String adminIndex(Model model, HttpSession session) {
        User loginUser = UserUtil.getLoginUser(session);
        model.addAttribute("user", loginUser); // 必须传递
        return "index";
    }

    // 新增：修改密码接口（统一处理user/pwd请求）
    @GetMapping("/user/pwd")
    public String toPwdPage() {
        return "user/pwd";
    }

    @PostMapping("/user/pwd")
    public String updatePwd(
            @RequestParam String oldPwd,
            @RequestParam String newPwd,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        User loginUser = UserUtil.getLoginUser(session);
        boolean success = userService.updatePwd(loginUser.getId(), oldPwd, newPwd);
        if (success) {
            redirectAttributes.addFlashAttribute("msg", "密码修改成功！");
        } else {
            redirectAttributes.addFlashAttribute("msg", "原密码错误，修改失败！");
        }
        return "redirect:/user/pwd";
    }

    // 新增：个人中心接口
    @GetMapping("/user/info")
    public String toInfoPage() {
        return "user/info";
    }
}