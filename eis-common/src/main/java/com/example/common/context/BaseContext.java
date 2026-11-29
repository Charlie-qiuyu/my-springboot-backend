package com.example.common.context;

/**
 * 用户上下文 - ThreadLocal存储当前登录用户信息
 */
public class BaseContext {

    private static ThreadLocal<Long> currentId = new ThreadLocal<>();
    private static ThreadLocal<String> currentUsername = new ThreadLocal<>();
    private static ThreadLocal<String> currentRealName = new ThreadLocal<>();
    private static ThreadLocal<String> currentRole = new ThreadLocal<>();
    private static ThreadLocal<Long> currentDeptId = new ThreadLocal<>();
    private static ThreadLocal<String> clientType = new ThreadLocal<>(); // ADMIN 或 EMPLOYEE

    public static void setCurrentId(Long id) {
        currentId.set(id);
    }

    public static Long getCurrentId() {
        return currentId.get();
    }

    public static void setCurrentUsername(String username) {
        currentUsername.set(username);
    }

    public static String getCurrentUsername() {
        return currentUsername.get();
    }

    public static void setCurrentRealName(String realName) {
        currentRealName.set(realName);
    }

    public static String getCurrentRealName() {
        return currentRealName.get();
    }

    public static void setCurrentRole(String role) {
        currentRole.set(role);
    }

    public static String getCurrentRole() {
        return currentRole.get();
    }

    public static void setCurrentDeptId(Long deptId) {
        currentDeptId.set(deptId);
    }

    public static Long getCurrentDeptId() {
        return currentDeptId.get();
    }

    public static void setClientType(String type) {
        clientType.set(type);
    }

    public static String getClientType() {
        return clientType.get();
    }

    public static void remove() {
        currentId.remove();
        currentUsername.remove();
        currentRealName.remove();
        currentRole.remove();
        currentDeptId.remove();
        clientType.remove();
    }
}
