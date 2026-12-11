package com.campushub.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages user login session and theme preference using SharedPreferences.
 */
public class SessionManager {
    private static final String PREF_NAME = "campushub_prefs";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_DARK_MODE = "dark_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createLoginSession(String name, String email) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Student");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "student@campus.edu");
    }

    public void logout() {
        boolean darkMode = isDarkMode();
        prefs.edit()
                .clear()
                .putBoolean(KEY_DARK_MODE, darkMode)
                .apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }
}
