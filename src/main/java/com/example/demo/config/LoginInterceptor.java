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

        // 1. 放行无需登录的请求：修正静态资源路径 + 新增业务放行规则
        if ("/login".equals(uri) || "/register".equals(uri) || "/captcha".equals(uri)
                // 正确的静态资源请求路径（匹配WebConfig中的放行规则）
                || uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")
                // 放行退出登录（避免拦截）
                || "/logout".equals(uri)) {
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
            String role = loginUser.getRole() == null ? "" : loginUser.getRole().trim().toLowerCase();
            if (!"admin".equals(role)) {
                response.sendRedirect("/index?msg=权限不足，仅管理员可访问！");
                return false;
            }
        }

        // 4. 所有校验通过，放行（包括修改密码、其他业务页面）
        return true;
    }
}