package lk.webpoint.util;

import lombok.Setter;

public class UserSession {
    @Setter
    private static String currentUserRole;
    @Setter
    private static String currentUsername;
    @Setter
    private static Integer currentUserId;

    // Additional session data that might be useful
    @Setter
    private static String currentUserNic;
    @Setter
    private static String currentUserContact;

    public static String getCurrentUserRole() {
        return currentUserRole;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static Integer getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentUserNic() {
        return currentUserNic;
    }

    public static String getCurrentUserContact() {
        return currentUserContact;
    }

    public static boolean isLoggedIn() {
        return currentUsername != null && currentUserRole != null;
    }

    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(currentUserRole) || "ShopOwner".equalsIgnoreCase(currentUserRole);
    }

    public static boolean isCashier() {
        return "Cashier".equalsIgnoreCase(currentUserRole);
    }

    public static boolean hasPermission(String requiredRole) {
        if (currentUserRole == null) return false;
        return currentUserRole.equalsIgnoreCase(requiredRole);
    }

    public static boolean hasAnyPermission(String... roles) {
        if (currentUserRole == null) return false;
        for (String role : roles) {
            if (currentUserRole.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    // Method to set all user data at once
    public static void setUserSession(Integer userId, String username, String userRole, String nic, String contact) {
        currentUserId = userId;
        currentUsername = username;
        currentUserRole = userRole;
        currentUserNic = nic;
        currentUserContact = contact;
    }

    // Method to set basic user session (backward compatibility)
    public static void setUserSession(String username, String userRole) {
        currentUsername = username;
        currentUserRole = userRole;
        currentUserId = null;
        currentUserNic = null;
        currentUserContact = null;
    }

    public static void clearSession() {
        currentUserRole = null;
        currentUsername = null;
        currentUserId = null;
        currentUserNic = null;
        currentUserContact = null;
    }

    // Method to get session info as string for debugging
    public static String getSessionInfo() {
        return String.format("UserSession{username=%s, role=%s, userId=%d, nic=%s, contact=%s}",
                currentUsername,
                currentUserRole,
                currentUserId,
                currentUserNic,
                currentUserContact);
    }

    // Method to check if session has expired (optional timeout feature)
    private static long lastActivityTime = System.currentTimeMillis();

    public static void updateActivityTime() {
        lastActivityTime = System.currentTimeMillis();
    }

    public static boolean isSessionExpired(long timeoutMinutes) {
        long timeoutMillis = timeoutMinutes * 60 * 1000;
        return (System.currentTimeMillis() - lastActivityTime) > timeoutMillis;
    }

    public static long getLastActivityTime() {
        return lastActivityTime;
    }
}