package com.notekeeper.data.entity;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

/**
 * Room relation class that pairs a Note with all of its associated Tags
 * through the NoteTagCrossRef junction table.
 */
public class NoteWithTags {

    @Embedded
    private Note mNote;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = NoteTagCrossRef.class,
                    parentColumn = "note_id",
                    entityColumn = "tag_id"
            )
    )
    private List<Tag> mTags;

    public Note getMNote() {
        return mNote;
    }

    public void setMNote(Note mNote) {
        this.mNote = mNote;
    }

    public List<Tag> getMTags() {
        return mTags;
    }

    public void setMTags(List<Tag> mTags) {
        this.mTags = mTags;
    }
}
