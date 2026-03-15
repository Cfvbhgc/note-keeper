package com.notekeeper.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Junction table for the many-to-many relationship between Notes and Tags.
 * Foreign keys ensure referential integrity on delete.
 */
@Entity(tableName = "note_tag_cross_ref",
        primaryKeys = {"note_id", "tag_id"},
        foreignKeys = {
                @ForeignKey(entity = Note.class,
                        parentColumns = "id",
                        childColumns = "note_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Tag.class,
                        parentColumns = "id",
                        childColumns = "tag_id",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index(value = "note_id"),
                @Index(value = "tag_id")
        })
public class NoteTagCrossRef {

    @ColumnInfo(name = "note_id")
    private long mNoteId;

    @ColumnInfo(name = "tag_id")
    private long mTagId;

    public NoteTagCrossRef(long mNoteId, long mTagId) {
        this.mNoteId = mNoteId;
        this.mTagId = mTagId;
    }

    public long getMNoteId() {
        return mNoteId;
    }

    public void setMNoteId(long mNoteId) {
        this.mNoteId = mNoteId;
    }

    public long getMTagId() {
        return mTagId;
    }

    public void setMTagId(long mTagId) {
        this.mTagId = mTagId;
    }
}
