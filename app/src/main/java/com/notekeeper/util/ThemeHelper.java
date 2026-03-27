package com.notekeeper.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Utility class that manages the application's dark/light theme state.
 * Persists the user's preference to SharedPreferences and applies it
 * at app startup.
 */
public class ThemeHelper {

    private static final String PREFS_NAME = "note_keeper_prefs";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private final SharedPreferences mPreferences;

    public ThemeHelper(@NonNull Context context) {
        mPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Reads the saved theme preference and applies it globally.
     * Should be called in Application.onCreate() before any Activity renders.
     */
    public void applySavedTheme() {
        boolean isDarkMode = mPreferences.getBoolean(KEY_DARK_MODE, false);
        applyTheme(isDarkMode);
    }

    /**
     * Toggles between dark and light mode, persists the new preference,
     * and applies it immediately. The calling Activity should call
     * {@code recreate()} after this to see the change.
     */
    public void toggleTheme() {
        boolean currentDark = isDarkModeEnabled();
        boolean newDark = !currentDark;

        mPreferences.edit()
                .putBoolean(KEY_DARK_MODE, newDark)
                .apply();

        applyTheme(newDark);
    }

    /**
     * Returns whether dark mode is currently enabled in the saved preferences.
     */
    public boolean isDarkModeEnabled() {
        return mPreferences.getBoolean(KEY_DARK_MODE, false);
    }

    /**
     * Applies the given theme mode using AppCompatDelegate so it takes
     * effect across all activities.
     */
    private void applyTheme(boolean darkMode) {
        if (darkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
