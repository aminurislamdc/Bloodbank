package com.bubt.bloodbank.service;

public class SessionManager {
    public static final String ROLE_PUBLIC = "PUBLIC_GUEST";
    public static final String ROLE_MEMBER = "MEMBER";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_SYS_ADMIN = "SYS_ADMIN";

    private static int userId = 0;
    private static String username = "guest";
    private static String fullName = "Guest Visitor";
    private static String role = ROLE_PUBLIC;
    private static String bloodGroup = "";
    private static boolean mustChangePassword = false;

    public static void login(int id, String user, String name, String userRole, String bg, boolean forcePassChange) {
        userId = id;
        username = user;
        fullName = (name != null && !name.isBlank()) ? name : user;
        role = userRole;
        bloodGroup = bg != null ? bg : "";
        mustChangePassword = forcePassChange;
    }

    public static void logout() {
        userId = 0;
        username = "guest";
        fullName = "Guest Visitor";
        role = ROLE_PUBLIC;
        bloodGroup = "";
        mustChangePassword = false;
    }

    public static boolean isLoggedIn() {
        return !ROLE_PUBLIC.equals(role);
    }

    public static boolean isSysAdmin() {
        return ROLE_SYS_ADMIN.equals(role);
    }

    public static boolean isManager() {
        return ROLE_MANAGER.equals(role);
    }

    public static boolean isMember() {
        return ROLE_MEMBER.equals(role);
    }

    public static boolean isStaff() {
        return isSysAdmin() || isManager();
    }

    public static int getUserId() { return userId; }
    public static String getUsername() { return username; }
    public static String getFullName() { return fullName; }
    public static String getRole() { return role; }
    public static String getBloodGroup() { return bloodGroup; }
    public static boolean isMustChangePassword() { return mustChangePassword; }
    public static void setMustChangePassword(boolean flag) { mustChangePassword = flag; }

    public static String getRoleDisplayBadge() {
        return switch (role) {
            case ROLE_SYS_ADMIN -> "ADMIN: " + fullName;
            case ROLE_MANAGER -> "MANAGER: " + fullName;
            case ROLE_MEMBER -> "MEMBER: " + fullName;
            default -> "GUEST MODE";
        };
    }
}