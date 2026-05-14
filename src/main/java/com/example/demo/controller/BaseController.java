package com.example.demo.controller;
import com.example.demo.entity.LoginLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.LoginLogMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.time.LocalDateTime;

@Controller
public class BaseController {
    @Autowired
    private DefaultKaptcha kaptcha;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LoginLogMapper logMapper;

    // 验证码
    @GetMapping("/captcha")
    public void captcha(HttpServletRequest req, HttpServletResponse res) throws Exception{
        String code = kaptcha.createText();
        req.getSession().setAttribute("code", code);
        BufferedImage img = kaptcha.createImage(code);
        res.setContentType("image/jpeg");
        OutputStream os = res.getOutputStream();
        ImageIO.write(img, "jpg", os);
        os.close();
    }

    // 登录页
    @GetMapping("/login")
    public String login(){ return "login"; }

    // 注册页
    @GetMapping("/register")
    public String register(){ return "register"; }

    // 首页
    @GetMapping("/index")
    public String index(){ return "index"; }

    // 个人中心
    @GetMapping("/user/info")
    public String info(){ return "user/info"; }

    // 修改密码页
    @GetMapping("/user/pwd")
    public String pwd(){ return "user/pwd"; }

    // 管理员-用户列表
    @GetMapping("/admin/user")
    public String adminUser(Model m){
        m.addAttribute("list", userMapper.list());
        return "admin/user";
    }

    // 管理员-登录日志
    @GetMapping("/admin/log")
    public String adminLog(Model m){
        m.addAttribute("list", logMapper.list());
        return "admin/log";
    }

    // 登录
    // 找到 BaseController 中处理登录的 @PostMapping("/login") 方法，修改如下：
    @PostMapping("/login")
    public String login(String username, String password, String captcha,
                        HttpServletRequest req, RedirectAttributes attr) {
        // 1. 先校验验证码（最容易忽略！）
        String code = (String) req.getSession().getAttribute("code");
        if (code == null || !code.equalsIgnoreCase(captcha)) {
            attr.addFlashAttribute("msg", "验证码错误！"); // 不是密码错，是验证码错
            return "redirect:/login";
        }

        // 2. 校验账号密码
        User user = userService.login(username, password);
        if (user == null) {
            attr.addFlashAttribute("msg", "账号/密码错误或账号禁用！");
            return "redirect:/login";
        }

        // 3. 关键：登录成功后存入Session
        req.getSession().setAttribute("loginUser", user);

        // 4. 记录日志（可选）
        LoginLog log = new LoginLog();
        log.setUsername(username);
        log.setIp(req.getRemoteAddr());
        log.setLoginTime(LocalDateTime.now());
        logMapper.add(log);

        return "redirect:/index";
    }

    // 注册
    @PostMapping("/register")
    public String register(User user, String repassword, String captcha,
                           HttpServletRequest req, RedirectAttributes attr){
        if(!user.getPassword().equals(repassword)){
            attr.addFlashAttribute("msg","两次密码不一致");
            return "redirect:/register";
        }
        String code = (String) req.getSession().getAttribute("code");
        if(code == null || !code.equalsIgnoreCase(captcha)){
            attr.addFlashAttribute("msg","验证码错误");
            return "redirect:/register";
        }
        boolean ok = userService.register(user);
        if(ok){
            attr.addFlashAttribute("msg","注册成功");
            return "redirect:/login";
        }else{
            attr.addFlashAttribute("msg","用户名已存在");
            return "redirect:/register";
        }
    }

    // 修改密码
    @PostMapping("/user/pwd")
    public String updatePwd(String oldPwd, String newPwd, HttpServletRequest req, RedirectAttributes attr){
        User user = (User) req.getSession().getAttribute("loginUser");
        boolean ok = userService.updatePwd(user.getId(), oldPwd, newPwd);
        if(ok){
            attr.addFlashAttribute("msg","修改成功，请重新登录");
            req.getSession().invalidate();
            return "redirect:/login";
        }else{
            attr.addFlashAttribute("msg","原密码错误");
            return "redirect:/user/pwd";
        }
    }

    // 管理员-禁用/启用
    @GetMapping("/admin/user/status")
    public String status(Integer id, Integer status){
        userMapper.updateStatus(id, status);
        return "redirect:/admin/user";
    }

    // 管理员-删除
    @GetMapping("/admin/user/del")
    public String del(Integer id){
        userMapper.delete(id);
        return "redirect:/admin/user";
    }

    // 退出
    @GetMapping("/logout")
    public String logout(HttpServletRequest req){
        req.getSession().invalidate();
        return "redirect:/login";
    }
}