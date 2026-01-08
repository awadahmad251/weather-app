package com.weather.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * PreferenceManager - Handles SharedPreferences for persistent storage
 * Stores: Theme selection, Login state, User preferences
 * 
 * Section 1.3 & 2.2: SharedPreferences implementation
 */
public class PreferenceManager {
    
    private static final String PREF_NAME = "WeatherAppPrefs";
    private static final String KEY_THEME = "selected_theme";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LAST_SEARCH = "last_search";
    
    // Theme constants
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_OCEAN = 2;
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;
    
    /**
     * Constructor - Initialize SharedPreferences
     */
    public PreferenceManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }
    
    // ==================== THEME MANAGEMENT ====================
    
    /**
     * Save selected theme to SharedPreferences
     * Section 1.3: Persist theme using SharedPreferences
     */
    public void setTheme(int themeId) {
        editor.putInt(KEY_THEME, themeId);
        editor.apply();
    }
    
    /**
     * Get saved theme from SharedPreferences
     * Section 1.4: Apply saved theme on app restart
     */
    public int getTheme() {
        return sharedPreferences.getInt(KEY_THEME, THEME_LIGHT);
    }
    
    // ==================== LOGIN STATE MANAGEMENT ====================
    
    /**
     * Set login state
     * Section 2.2: Store authentication flag
     */
    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }
    
    /**
     * Check if user is logged in
     * Section 2.3: Check flag on app launch
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Save username
     */
    public void setUsername(String username) {
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }
    
    /**
     * Get saved username
     */
    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }
    
    /**
     * Save last searched location
     */
    public void setLastSearch(String location) {
        editor.putString(KEY_LAST_SEARCH, location);
        editor.apply();
    }
    
    /**
     * Get last searched location
     */
    public String getLastSearch() {
        return sharedPreferences.getString(KEY_LAST_SEARCH, "");
    }
    
    /**
     * Clear all preferences (logout)
     */
    public void clearAll() {
        int savedTheme = getTheme(); // Keep theme preference
        editor.clear();
        editor.putInt(KEY_THEME, savedTheme);
        editor.apply();
    }
    
    /**
     * Logout user - clear login state but keep preferences
     */
    public void logout() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.remove(KEY_USERNAME);
        editor.apply();
    }
}
