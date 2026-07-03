package com.chms.child_health_system.common;

public final class UserContext {

    // 每个请求线程保存一份当前登录用户，供 Controller/Service 读取
    private static final ThreadLocal<TokenStore.LoginUser> CURRENT_USER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(TokenStore.LoginUser user) {
        CURRENT_USER.set(user);
    }

    public static TokenStore.LoginUser get() {
        return CURRENT_USER.get();
    }

    public static Integer getUserId() {
        TokenStore.LoginUser user = get();
        return user == null ? null : user.id();
    }

    public static String getRole() {
        TokenStore.LoginUser user = get();
        return user == null ? null : user.role();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
