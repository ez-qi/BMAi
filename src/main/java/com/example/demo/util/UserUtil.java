package com.example.demo.util;

import com.example.demo.entity.User;
import jakarta.servlet.http.HttpSession;

/**
 * 用户相关通用工具类：抽离重复的登录用户获取、权限校验逻辑
 */
public class UserUtil {

    // 获取当前登录用户（null=未登录）
    public static User getLoginUser(HttpSession session) {
        return (User) session.getAttribute("loginUser");
    }

    // 校验是否为管理员（true=是管理员）
    public static boolean isAdmin(HttpSession session) {
        User loginUser = getLoginUser(session);
        if (loginUser == null) return false;
        String role = loginUser.getRole() == null ? "" : loginUser.getRole().trim().toLowerCase();
        return "admin".equals(role);
    }

    // 禁止实例化
    private UserUtil() {}
}