package com.notekeeper.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.notekeeper.data.entity.Note;
import com.notekeeper.data.entity.NoteTagCrossRef;
import com.notekeeper.data.entity.Tag;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room database singleton. Holds references to the Note and Tag DAOs.
 * Version 1 — initial schema with notes, tags, and the junction table.
 */
@Database(
        entities = {Note.class, Tag.class, NoteTagCrossRef.class},
        version = 1,
        exportSchema = true
)
public abstract class NoteDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "note_keeper_db";
    private static volatile NoteDatabase sInstance;

    /**
     * Shared executor for running database writes off the main thread.
     * Four threads should be sufficient for typical note-taking workloads.
     */
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    public abstract NoteDao noteDao();

    public abstract TagDao tagDao();

    /**
     * Returns the singleton instance of the database, creating it on
     * first access with a pre-populate callback that inserts default tags.
     */
    @NonNull
    public static NoteDatabase getInstance(@NonNull Context context) {
        if (sInstance == null) {
            synchronized (NoteDatabase.class) {
                if (sInstance == null) {
                    sInstance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    NoteDatabase.class,
                                    DATABASE_NAME)
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return sInstance;
    }

    /**
     * Callback that seeds the database with a handful of default tags
     * so new users have something to start with.
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback =
            new RoomDatabase.Callback() {
                @Override
                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                    super.onCreate(db);
                    databaseWriteExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (sInstance == null) {
                                return;
                            }
                            TagDao tagDao = sInstance.tagDao();
                            tagDao.insert(new Tag(0, "Personal", "#4CAF50"));
                            tagDao.insert(new Tag(0, "Work", "#2196F3"));
                            tagDao.insert(new Tag(0, "Ideas", "#FF9800"));
                            tagDao.insert(new Tag(0, "Important", "#F44336"));
                            tagDao.insert(new Tag(0, "Shopping", "#9C27B0"));
                        }
                    });
                }
            };
}
