package com.example.demo.config;

import com.example.demo.util.UserUtil;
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

        // 1. 放行无需登录的请求（精简规则，保留核心）
        if ("/login".equals(uri) || "/register".equals(uri) || "/captcha".equals(uri)
                || uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")
                || "/logout".equals(uri)) {
            return true;
        }

        HttpSession session = request.getSession();
        // 2. 校验登录状态（复用工具类）
        if (UserUtil.getLoginUser(session) == null) {
            response.sendRedirect("/login");
            return false;
        }

        // 3. 校验管理员角色（复用工具类，简化逻辑）
        if (uri.startsWith("/admin/") && !UserUtil.isAdmin(session)) {
            response.sendRedirect("/index?msg=权限不足，仅管理员可访问！");
            return false;
        }

        // 4. 所有校验通过，放行
        return true;
    }
}