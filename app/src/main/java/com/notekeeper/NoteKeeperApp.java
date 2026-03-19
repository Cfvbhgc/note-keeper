package com.notekeeper;

import android.app.Application;

import androidx.annotation.NonNull;

import com.notekeeper.data.db.NoteDatabase;
import com.notekeeper.data.repository.NoteRepository;
import com.notekeeper.util.ThemeHelper;

/**
 * Application class responsible for initializing core components
 * such as the Room database and the shared repository instance.
 */
public class NoteKeeperApp extends Application {

    private NoteDatabase mDatabase;
    private NoteRepository mRepository;

    @Override
    public void onCreate() {
        super.onCreate();

        // Apply saved theme preference before any activity renders
        ThemeHelper themeHelper = new ThemeHelper(this);
        themeHelper.applySavedTheme();

        // Initialize database singleton
        mDatabase = NoteDatabase.getInstance(this);

        // Build repository with DAO references
        mRepository = new NoteRepository(
                mDatabase.noteDao(),
                mDatabase.tagDao()
        );
    }

    /**
     * Provides the shared NoteRepository instance to ViewModels and other
     * components that need data access.
     */
    @NonNull
    public NoteRepository getRepository() {
        return mRepository;
    }

    @NonNull
    public NoteDatabase getDatabase() {
        return mDatabase;
    }
}
