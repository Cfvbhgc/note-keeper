package com.notekeeper.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.notekeeper.data.entity.Tag;

import java.util.List;

/**
 * Data Access Object for the tags table. Supports standard CRUD
 * and a few utility queries for the tag picker UI.
 */
@Dao
public interface TagDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Tag tag);

    @Update
    void update(Tag tag);

    @Delete
    void delete(Tag tag);

    @Query("SELECT * FROM tags ORDER BY name ASC")
    LiveData<List<Tag>> getAllTags();

    @Query("SELECT * FROM tags ORDER BY name ASC")
    List<Tag> getAllTagsSync();

    @Query("SELECT * FROM tags WHERE id = :tagId LIMIT 1")
    Tag getTagByIdSync(long tagId);

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    Tag getTagByNameSync(String name);

    @Query("SELECT t.* FROM tags t " +
            "INNER JOIN note_tag_cross_ref ref ON t.id = ref.tag_id " +
            "WHERE ref.note_id = :noteId " +
            "ORDER BY t.name ASC")
    LiveData<List<Tag>> getTagsForNote(long noteId);

    @Query("SELECT t.* FROM tags t " +
            "INNER JOIN note_tag_cross_ref ref ON t.id = ref.tag_id " +
            "WHERE ref.note_id = :noteId " +
            "ORDER BY t.name ASC")
    List<Tag> getTagsForNoteSync(long noteId);

    @Query("SELECT COUNT(*) FROM tags")
    LiveData<Integer> getTagCount();
}
