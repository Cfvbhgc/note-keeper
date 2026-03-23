package com.notekeeper.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.notekeeper.R;
import com.notekeeper.data.entity.Note;
import com.notekeeper.ui.main.MainActivity;
import com.notekeeper.ui.main.NoteAdapter;

import java.util.List;

/**
 * Fragment with a search bar and a results list. Queries are debounced
 * through the ViewModel so the database is not hit on every keystroke.
 */
public class SearchFragment extends Fragment implements NoteAdapter.OnNoteClickListener {

    private SearchViewModel mViewModel;
    private EditText mSearchInput;
    private RecyclerView mResultsRecyclerView;
    private NoteAdapter mResultsAdapter;
    private TextView mNoResultsText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mSearchInput = view.findViewById(R.id.edit_text_search);
        mResultsRecyclerView = view.findViewById(R.id.recycler_view_search_results);
        mNoResultsText = view.findViewById(R.id.text_no_results);

        mResultsAdapter = new NoteAdapter(this);
        mResultsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        mResultsRecyclerView.setAdapter(mResultsAdapter);

        mViewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        mSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // no-op
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // no-op
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                mViewModel.setSearchQuery(query);
            }
        });

        mViewModel.getSearchResults().observe(getViewLifecycleOwner(), new Observer<List<Note>>() {
            @Override
            public void onChanged(List<Note> notes) {
                if (notes == null || notes.isEmpty()) {
                    mNoResultsText.setVisibility(View.VISIBLE);
                    mResultsRecyclerView.setVisibility(View.GONE);
                } else {
                    mNoResultsText.setVisibility(View.GONE);
                    mResultsRecyclerView.setVisibility(View.VISIBLE);
                    mResultsAdapter.submitList(notes);
                }
            }
        });

        // Auto-focus the search field
        mSearchInput.requestFocus();
    }

    // ---- NoteAdapter.OnNoteClickListener ----

    @Override
    public void onNoteClick(@NonNull Note note) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openNoteDetail(note.getMId());
        }
    }

    @Override
    public void onNoteLongClick(@NonNull Note note) {
        // TODO: implement long-press actions in search results
    }
}
