package com.notekeeper.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.notekeeper.data.db.NoteDao;
import com.notekeeper.data.db.NoteDatabase;
import com.notekeeper.data.db.TagDao;
import com.notekeeper.data.entity.Note;
import com.notekeeper.data.entity.NoteTagCrossRef;
import com.notekeeper.data.entity.NoteWithTags;
import com.notekeeper.data.entity.Tag;

import java.util.List;

/**
 * Repository that abstracts access to the notes and tags data sources.
 * All write operations are dispatched to the database write executor
 * so the calling thread (typically main) is never blocked.
 */
public class NoteRepository {

    private final NoteDao mNoteDao;
    private final TagDao mTagDao;
    private final LiveData<List<Note>> mAllNotes;
    private final LiveData<List<Tag>> mAllTags;

    public NoteRepository(@NonNull NoteDao noteDao, @NonNull TagDao tagDao) {
        mNoteDao = noteDao;
        mTagDao = tagDao;
        mAllNotes = mNoteDao.getAllNotes();
        mAllTags = mTagDao.getAllTags();
    }

    // ---- Note operations ----

    @NonNull
    public LiveData<List<Note>> getAllNotes() {
        return mAllNotes;
    }

    @NonNull
    public LiveData<Note> getNoteById(long noteId) {
        return mNoteDao.getNoteById(noteId);
    }

    @NonNull
    public LiveData<List<Note>> searchNotes(@NonNull String query) {
        return mNoteDao.searchByTitle(query);
    }

    @NonNull
    public LiveData<List<Note>> getNotesByTag(@NonNull String tagName) {
        return mNoteDao.getByTag(tagName);
    }

    @NonNull
    public LiveData<List<NoteWithTags>> getAllNotesWithTags() {
        return mNoteDao.getAllNotesWithTags();
    }

    @NonNull
    public LiveData<NoteWithTags> getNoteWithTags(long noteId) {
        return mNoteDao.getNoteWithTags(noteId);
    }

    @NonNull
    public LiveData<List<Note>> getAllNotesByCreatedDate() {
        return mNoteDao.getAllNotesByCreatedDate();
    }

    @NonNull
    public LiveData<List<Note>> getAllNotesSortedByTitle() {
        return mNoteDao.getAllNotesSortedByTitle();
    }

    /**
     * Inserts a new note on a background thread. The provided callback
     * receives the generated row ID once the insert completes.
     */
    public void insertNote(@NonNull Note note, @Nullable OnNoteInsertedCallback callback) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                long id = mNoteDao.insert(note);
                if (callback != null) {
                    callback.onNoteInserted(id);
                }
            }
        });
    }

    public void updateNote(@NonNull Note note) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                note.setMUpdatedAt(System.currentTimeMillis());
                mNoteDao.update(note);
            }
        });
    }

    public void deleteNote(@NonNull Note note) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mNoteDao.delete(note);
            }
        });
    }

    public void deleteNoteById(long noteId) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mNoteDao.deleteById(noteId);
            }
        });
    }

    // ---- Tag operations ----

    @NonNull
    public LiveData<List<Tag>> getAllTags() {
        return mAllTags;
    }

    @NonNull
    public LiveData<List<Tag>> getTagsForNote(long noteId) {
        return mTagDao.getTagsForNote(noteId);
    }

    public void insertTag(@NonNull Tag tag) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mTagDao.insert(tag);
            }
        });
    }

    public void deleteTag(@NonNull Tag tag) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mTagDao.delete(tag);
            }
        });
    }

    // ---- Cross-reference operations ----

    /**
     * Associates a tag with a note. Duplicate associations are silently
     * ignored thanks to the IGNORE conflict strategy on the DAO insert.
     */
    public void addTagToNote(long noteId, long tagId) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mNoteDao.insertNoteTagCrossRef(new NoteTagCrossRef(noteId, tagId));
            }
        });
    }

    public void removeTagFromNote(long noteId, long tagId) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mNoteDao.deleteNoteTagCrossRef(new NoteTagCrossRef(noteId, tagId));
            }
        });
    }

    /**
     * Replaces all tag associations for a note in a single transaction.
     * First removes existing associations, then inserts the new set.
     */
    public void setTagsForNote(long noteId, @NonNull List<Long> tagIds) {
        NoteDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                mNoteDao.deleteAllTagsForNote(noteId);
                for (Long tagId : tagIds) {
                    mNoteDao.insertNoteTagCrossRef(new NoteTagCrossRef(noteId, tagId));
                }
            }
        });
    }

    @NonNull
    public LiveData<Integer> getNoteCount() {
        return mNoteDao.getNoteCount();
    }

    /**
     * Callback interface for async note insertion, delivers the new row ID.
     */
    public interface OnNoteInsertedCallback {
        void onNoteInserted(long noteId);
    }
}
