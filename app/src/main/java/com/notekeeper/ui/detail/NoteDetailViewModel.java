package com.notekeeper.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.notekeeper.NoteKeeperApp;
import com.notekeeper.data.entity.Note;
import com.notekeeper.data.entity.Tag;
import com.notekeeper.data.repository.NoteRepository;

import java.util.List;

/**
 * ViewModel for the note detail screen. Exposes LiveData for the note
 * being viewed/edited and coordinates save/delete actions through the
 * repository.
 */
public class NoteDetailViewModel extends AndroidViewModel {

    private final NoteRepository mRepository;
    private final MutableLiveData<Long> mNoteIdLiveData = new MutableLiveData<>();
    private final LiveData<Note> mNote;

    public NoteDetailViewModel(@NonNull Application application) {
        super(application);
        NoteKeeperApp app = (NoteKeeperApp) application;
        mRepository = app.getRepository();

        // switchMap: whenever mNoteIdLiveData changes, fetch the
        // corresponding note from the repository
        mNote = Transformations.switchMap(mNoteIdLiveData, new androidx.arch.core.util.Function<Long, LiveData<Note>>() {
            @Override
            public LiveData<Note> apply(Long noteId) {
                if (noteId == null || noteId < 0) {
                    return new MutableLiveData<>(null);
                }
                return mRepository.getNoteById(noteId);
            }
        });
    }

    /**
     * Sets the note ID to observe. Triggers a switchMap that loads the note.
     */
    public void loadNote(long noteId) {
        mNoteIdLiveData.setValue(noteId);
    }

    @NonNull
    public LiveData<Note> getNote() {
        return mNote;
    }

    @NonNull
    public LiveData<List<Tag>> getTagsForNote(long noteId) {
        return mRepository.getTagsForNote(noteId);
    }

    /**
     * Inserts a new note and notifies the caller of the generated ID
     * via the callback so that tag associations can be created.
     */
    public void insertNote(@NonNull Note note, @NonNull OnNoteSavedCallback callback) {
        mRepository.insertNote(note, new NoteRepository.OnNoteInsertedCallback() {
            @Override
            public void onNoteInserted(long noteId) {
                callback.onSaved(noteId);
            }
        });
    }

    public void updateNote(@NonNull Note note) {
        mRepository.updateNote(note);
    }

    public void deleteNoteById(long noteId) {
        mRepository.deleteNoteById(noteId);
    }

    public void setTagsForNote(long noteId, @NonNull List<Long> tagIds) {
        mRepository.setTagsForNote(noteId, tagIds);
    }

    /**
     * Callback for notifying the fragment when a note has been saved.
     */
    public interface OnNoteSavedCallback {
        void onSaved(long noteId);
    }
}
