package com.notekeeper.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.notekeeper.NoteKeeperApp;
import com.notekeeper.data.entity.Note;
import com.notekeeper.data.repository.NoteRepository;

import java.util.Collections;
import java.util.List;

/**
 * ViewModel backing the search screen. Uses a switchMap on the query
 * LiveData so that results update reactively as the user types.
 */
public class SearchViewModel extends AndroidViewModel {

    private final NoteRepository mRepository;
    private final MutableLiveData<String> mQueryLiveData = new MutableLiveData<>("");
    private final LiveData<List<Note>> mSearchResults;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        NoteKeeperApp app = (NoteKeeperApp) application;
        mRepository = app.getRepository();

        mSearchResults = Transformations.switchMap(mQueryLiveData, new androidx.arch.core.util.Function<String, LiveData<List<Note>>>() {
            @Override
            public LiveData<List<Note>> apply(String query) {
                if (query == null || query.isEmpty()) {
                    // Return all notes when the query is blank
                    return mRepository.getAllNotes();
                }
                return mRepository.searchNotes(query);
            }
        });
    }

    /**
     * Called by the fragment whenever the search input text changes.
     */
    public void setSearchQuery(@NonNull String query) {
        // Only trigger a new query if the value actually changed
        String current = mQueryLiveData.getValue();
        if (current == null || !current.equals(query)) {
            mQueryLiveData.setValue(query);
        }
    }

    @NonNull
    public LiveData<List<Note>> getSearchResults() {
        return mSearchResults;
    }
}
