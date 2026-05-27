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

        // 放行无需登录的请求
        if ("/login".equals(uri) || "/register".equals(uri) || "/captcha".equals(uri)
                || uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")
                || "/logout".equals(uri)) {
            return true;
        }

        // 校验登录状态
        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect("/login");
            return false;
        }

        // 校验管理员角色（仅 /admin/** 路径需要）
        if (uri.startsWith("/admin/")) {
            String role = loginUser.getRole() == null ? "" : loginUser.getRole().trim().toLowerCase();
            if (!"admin".equals(role)) {
                response.sendRedirect("/index?msg=权限不足，仅管理员可访问！");
                return false;
            }
        }

        return true;
    }
}