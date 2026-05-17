package com.museum.frontend.util;

/**
 * Basic frontend-only admin session state.
 * No backend security framework is introduced by design.
 *
 * FIX: Added no-arg login() method because AdminController calls AdminSession.login()
 *      after it validates the credentials itself. The original code had only
 *      login(String username, String password), which caused a compile error.
 */
public final class AdminSession {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static boolean authenticated = false;

    private AdminSession() {}

    /**
     * Validate credentials and set session. Returns true on success.
     */
    public static boolean login(String username, String password) {
        authenticated = ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
        return authenticated;
    }

    /**
     * FIX: No-arg login used by AdminController after it already validated credentials.
     */
    public static void login() {
        authenticated = true;
    }

    public static boolean isAuthenticated() {
        return authenticated;
    }

    public static void logout() {
        authenticated = false;
    }
}
