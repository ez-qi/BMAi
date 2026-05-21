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

        // 1. 放行无需登录的请求
        if ("/login".equals(uri) || "/register".equals(uri) || "/captcha".equals(uri)
                || uri.startsWith("/src/main/static/resources/css/") || uri.startsWith("/js/")) {
            return true;
        }

        // 2. 校验登录状态
        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect("/login");
            return false;
        }

        // 3. 校验管理员角色（仅/admin/**路径需要）
        if (uri.startsWith("/admin/")) {
            // 严格校验角色：去空格、转小写，避免数据库存储格式问题
            String role = loginUser.getRole() == null ? "" : loginUser.getRole().trim().toLowerCase();
            if (!"admin".equals(role)) {
                // 非管理员重定向到普通首页，并提示权限不足
                response.sendRedirect("/index?msg=权限不足，仅管理员可访问！");
                return false;
            }
        }

        // 4. 放行
        return true;
    }
}