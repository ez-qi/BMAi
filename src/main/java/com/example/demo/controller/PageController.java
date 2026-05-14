package com.example.demo.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.awt.image.BufferedImage;
import java.io.OutputStream;

@Controller
public class PageController {

    @Autowired
    private DefaultKaptcha defaultKaptcha;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/index")
    public String indexPage() {
        return "index";
    }

    // 生成验证码图片接口
    @GetMapping("/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 1. 生成验证码文本
        String captchaText = defaultKaptcha.createText();
        // 2. 存入session
        request.getSession().setAttribute("captcha", captchaText);
        // 3. 生成图片
        BufferedImage image = defaultKaptcha.createImage(captchaText);
        // 4. 响应图片
        response.setContentType("image/jpeg");
        OutputStream os = response.getOutputStream();

        // 这里用 javax.imageio.ImageIO 就不会报错了！
        javax.imageio.ImageIO.write(image, "jpg", os);

        os.flush();
        os.close();
    }
}