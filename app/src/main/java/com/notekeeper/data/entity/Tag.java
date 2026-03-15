package com.notekeeper.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Room entity for note tags. Each tag has a unique name so we can
 * prevent duplicates at the database level.
 */
@Entity(tableName = "tags",
        indices = {@Index(value = "name", unique = true)})
public class Tag {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private long mId;

    @NonNull
    @ColumnInfo(name = "name")
    private String mName;

    @NonNull
    @ColumnInfo(name = "color")
    private String mColor;

    public Tag(long mId, @NonNull String mName, @NonNull String mColor) {
        this.mId = mId;
        this.mName = mName;
        this.mColor = mColor;
    }

    public long getMId() {
        return mId;
    }

    public void setMId(long mId) {
        this.mId = mId;
    }

    @NonNull
    public String getMName() {
        return mName;
    }

    public void setMName(@NonNull String mName) {
        this.mName = mName;
    }

    @NonNull
    public String getMColor() {
        return mColor;
    }

    public void setMColor(@NonNull String mColor) {
        this.mColor = mColor;
    }

    @NonNull
    @Override
    public String toString() {
        return "Tag{id=" + mId + ", name='" + mName + "'}";
    }
}
