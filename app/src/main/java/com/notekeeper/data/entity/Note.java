package com.notekeeper.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Room entity representing a single note. Uses the Builder pattern
 * for convenient construction with optional fields.
 */
@Entity(tableName = "notes")
public class Note {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private long mId;

    @NonNull
    @ColumnInfo(name = "title")
    private String mTitle;

    @Nullable
    @ColumnInfo(name = "content")
    private String mContent;

    @NonNull
    @ColumnInfo(name = "color")
    private String mColor;

    @ColumnInfo(name = "is_pinned")
    private boolean mIsPinned;

    @ColumnInfo(name = "created_at")
    private long mCreatedAt;

    @ColumnInfo(name = "updated_at")
    private long mUpdatedAt;

    /**
     * Primary constructor used by Room for entity hydration.
     */
    public Note(long mId, @NonNull String mTitle, @Nullable String mContent,
                @NonNull String mColor, boolean mIsPinned, long mCreatedAt, long mUpdatedAt) {
        this.mId = mId;
        this.mTitle = mTitle;
        this.mContent = mContent;
        this.mColor = mColor;
        this.mIsPinned = mIsPinned;
        this.mCreatedAt = mCreatedAt;
        this.mUpdatedAt = mUpdatedAt;
    }

    /**
     * Private constructor for the Builder. Room will not use this.
     */
    @Ignore
    private Note(@NonNull Builder builder) {
        this.mId = builder.mId;
        this.mTitle = builder.mTitle;
        this.mContent = builder.mContent;
        this.mColor = builder.mColor;
        this.mIsPinned = builder.mIsPinned;
        this.mCreatedAt = builder.mCreatedAt;
        this.mUpdatedAt = builder.mUpdatedAt;
    }

    // --- Getters ---

    public long getMId() {
        return mId;
    }

    @NonNull
    public String getMTitle() {
        return mTitle;
    }

    @Nullable
    public String getMContent() {
        return mContent;
    }

    @NonNull
    public String getMColor() {
        return mColor;
    }

    public boolean isMIsPinned() {
        return mIsPinned;
    }

    public long getMCreatedAt() {
        return mCreatedAt;
    }

    public long getMUpdatedAt() {
        return mUpdatedAt;
    }

    // --- Setters (needed by Room and for in-place edits) ---

    public void setMId(long mId) {
        this.mId = mId;
    }

    public void setMTitle(@NonNull String mTitle) {
        this.mTitle = mTitle;
    }

    public void setMContent(@Nullable String mContent) {
        this.mContent = mContent;
    }

    public void setMColor(@NonNull String mColor) {
        this.mColor = mColor;
    }

    public void setMIsPinned(boolean mIsPinned) {
        this.mIsPinned = mIsPinned;
    }

    public void setMCreatedAt(long mCreatedAt) {
        this.mCreatedAt = mCreatedAt;
    }

    public void setMUpdatedAt(long mUpdatedAt) {
        this.mUpdatedAt = mUpdatedAt;
    }

    // TODO: consider adding an equals/hashCode override for DiffUtil

    /**
     * Builder for constructing Note instances with sensible defaults.
     * Timestamps default to current time; color defaults to the primary card color.
     */
    public static class Builder {
        private long mId = 0;
        private String mTitle = "";
        private String mContent = "";
        private String mColor = "#FFFFFF";
        private boolean mIsPinned = false;
        private long mCreatedAt = System.currentTimeMillis();
        private long mUpdatedAt = System.currentTimeMillis();

        public Builder() {
        }

        @NonNull
        public Builder setId(long id) {
            this.mId = id;
            return this;
        }

        @NonNull
        public Builder setTitle(@NonNull String title) {
            this.mTitle = title;
            return this;
        }

        @NonNull
        public Builder setContent(@Nullable String content) {
            this.mContent = content;
            return this;
        }

        @NonNull
        public Builder setColor(@NonNull String color) {
            this.mColor = color;
            return this;
        }

        @NonNull
        public Builder setPinned(boolean pinned) {
            this.mIsPinned = pinned;
            return this;
        }

        @NonNull
        public Builder setCreatedAt(long createdAt) {
            this.mCreatedAt = createdAt;
            return this;
        }

        @NonNull
        public Builder setUpdatedAt(long updatedAt) {
            this.mUpdatedAt = updatedAt;
            return this;
        }

        @NonNull
        public Note build() {
            return new Note(this);
        }
    }

    @NonNull
    @Override
    public String toString() {
        return "Note{" +
                "id=" + mId +
                ", title='" + mTitle + '\'' +
                ", pinned=" + mIsPinned +
                ", color='" + mColor + '\'' +
                '}';
    }
}
