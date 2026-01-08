package com.weather.app.utils;

import android.app.Activity;
import android.content.Context;

import com.weather.app.R;

/**
 * ThemeManager - Handles theme switching at runtime
 * 
 * Section 1.1 & 1.2: Theme implementation and runtime switching
 */
public class ThemeManager {
    
    /**
     * Apply theme to activity based on saved preference
     * Must be called in onCreate() BEFORE setContentView()
     * 
     * Section 1.4: Apply saved theme on app restart
     */
    public static void applyTheme(Activity activity) {
        PreferenceManager prefManager = new PreferenceManager(activity);
        int themeId = prefManager.getTheme();
        
        switch (themeId) {
            case PreferenceManager.THEME_DARK:
                activity.setTheme(R.style.Theme_WeatherApp_Dark);
                break;
            case PreferenceManager.THEME_OCEAN:
                activity.setTheme(R.style.Theme_WeatherApp_Ocean);
                break;
            case PreferenceManager.THEME_LIGHT:
            default:
                activity.setTheme(R.style.Theme_WeatherApp_Light);
                break;
        }
    }
    
    /**
     * Get theme name for display
     */
    public static String getThemeName(int themeId) {
        switch (themeId) {
            case PreferenceManager.THEME_DARK:
                return "Dark";
            case PreferenceManager.THEME_OCEAN:
                return "Ocean Blue";
            case PreferenceManager.THEME_LIGHT:
            default:
                return "Light";
        }
    }
    
    /**
     * Get theme resource ID
     */
    public static int getThemeResourceId(int themeId) {
        switch (themeId) {
            case PreferenceManager.THEME_DARK:
                return R.style.Theme_WeatherApp_Dark;
            case PreferenceManager.THEME_OCEAN:
                return R.style.Theme_WeatherApp_Ocean;
            case PreferenceManager.THEME_LIGHT:
            default:
                return R.style.Theme_WeatherApp_Light;
        }
    }
}
