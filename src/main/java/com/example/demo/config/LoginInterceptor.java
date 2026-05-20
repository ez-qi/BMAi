package com.example.demo.config;

import com.example.demo.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        // 放行登录页（GET）和登录提交（POST）
        if ("/login".equals(uri)) {
            return true;
        }
        // 放行其他无需登录的接口
        if ("/register".equals(uri) || "/captcha".equals(uri) || uri.startsWith("/css/") || uri.startsWith("/js/")) {
            return true;
        }
        // 校验登录状态
        HttpSession session = request.getSession();
        if (session.getAttribute("loginUser") == null) {
            response.sendRedirect("/login");
            return false;
        }
        return true;
    }
}