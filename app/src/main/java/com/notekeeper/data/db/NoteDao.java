package com.notekeeper.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.notekeeper.data.entity.Note;
import com.notekeeper.data.entity.NoteTagCrossRef;
import com.notekeeper.data.entity.NoteWithTags;

import java.util.List;

/**
 * Data Access Object for the notes table. All queries return LiveData
 * so the UI layer automatically observes changes.
 */
@Dao
public interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    @Query("DELETE FROM notes WHERE id = :noteId")
    void deleteById(long noteId);

    @Query("SELECT * FROM notes ORDER BY is_pinned DESC, updated_at DESC")
    LiveData<List<Note>> getAllNotes();

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    LiveData<Note> getNoteById(long noteId);

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    Note getNoteByIdSync(long noteId);

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' " +
            "OR content LIKE '%' || :query || '%' " +
            "ORDER BY is_pinned DESC, updated_at DESC")
    LiveData<List<Note>> searchByTitle(String query);

    /**
     * Retrieves notes that have a specific tag associated via the junction table.
     */
    @Query("SELECT n.* FROM notes n " +
            "INNER JOIN note_tag_cross_ref ref ON n.id = ref.note_id " +
            "INNER JOIN tags t ON ref.tag_id = t.id " +
            "WHERE t.name = :tagName " +
            "ORDER BY n.is_pinned DESC, n.updated_at DESC")
    LiveData<List<Note>> getByTag(String tagName);

    @Query("SELECT * FROM notes ORDER BY created_at DESC")
    LiveData<List<Note>> getAllNotesByCreatedDate();

    @Query("SELECT * FROM notes ORDER BY title ASC")
    LiveData<List<Note>> getAllNotesSortedByTitle();

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :noteId")
    LiveData<NoteWithTags> getNoteWithTags(long noteId);

    @Transaction
    @Query("SELECT * FROM notes ORDER BY is_pinned DESC, updated_at DESC")
    LiveData<List<NoteWithTags>> getAllNotesWithTags();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertNoteTagCrossRef(NoteTagCrossRef crossRef);

    @Delete
    void deleteNoteTagCrossRef(NoteTagCrossRef crossRef);

    @Query("DELETE FROM note_tag_cross_ref WHERE note_id = :noteId")
    void deleteAllTagsForNote(long noteId);

    @Query("SELECT COUNT(*) FROM notes")
    LiveData<Integer> getNoteCount();
}
