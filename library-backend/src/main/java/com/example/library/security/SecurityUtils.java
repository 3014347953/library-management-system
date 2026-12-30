package com.example.library.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 获取当前登录用户信息的工具类
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    public static CustomUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            return (CustomUserDetails) authentication.getPrincipal();
        }
        return null;
    }

    public static Long getCurrentUserId() {
        CustomUserDetails details = getCurrentUserDetails();
        return details == null ? null : details.getUser().getId();
    }

    public static String getCurrentUsername() {
        CustomUserDetails details = getCurrentUserDetails();
        return details == null ? null : details.getUsername();
    }

    public static boolean isAuthenticated() {
        return getCurrentUserDetails() != null;
    }

    /**
     * 当前用户是否拥有指定权限编码
     */
    public static boolean hasPermission(String code) {
        CustomUserDetails details = getCurrentUserDetails();
        return details != null && details.getPermissions() != null
                && details.getPermissions().contains(code);
    }
}
