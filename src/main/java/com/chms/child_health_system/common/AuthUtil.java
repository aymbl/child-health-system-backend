package com.chms.child_health_system.common;

import java.util.Arrays;

public final class AuthUtil {

    private AuthUtil() {
    }

    // 判断当前请求是否已经完成登录态校验
    public static boolean isLoggedIn() {
        return UserContext.get() != null;
    }

    // 统一获取当前登录用户 id，避免业务层继续信任前端传参
    public static Integer currentUserId() {
        return UserContext.getUserId();
    }

    public static String currentRole() {
        return UserContext.getRole();
    }

    // 单角色判断，适合 admin-only 等简单场景
    public static boolean hasRole(String role) {
        return role != null && role.equals(UserContext.getRole());
    }

    // 多角色判断，适合 admin + doctor / admin + parent 这种组合
    public static boolean hasAnyRole(String... roles) {
        String currentRole = UserContext.getRole();
        return currentRole != null && roles != null && Arrays.stream(roles).anyMatch(currentRole::equals);
    }

    public static boolean isAdmin() {
        return hasRole("admin");
    }
}
