package com.notekeeper.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.notekeeper.NoteKeeperApp;
import com.notekeeper.R;
import com.notekeeper.data.entity.Note;
import com.notekeeper.data.repository.NoteRepository;

import java.util.List;

/**
 * Fragment that displays a staggered grid of all notes. Observes
 * LiveData from the repository and updates the adapter automatically.
 */
public class NoteListFragment extends Fragment implements NoteAdapter.OnNoteClickListener {

    private static final int GRID_SPAN_COUNT = 2;

    private RecyclerView mRecyclerView;
    private NoteAdapter mNoteAdapter;
    private NoteRepository mRepository;
    private TextView mEmptyStateView;

    // Tracks which sort order is active so we can swap observers
    private MainActivity.SortOrder mCurrentSortOrder = MainActivity.SortOrder.LAST_UPDATED;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NoteKeeperApp app = (NoteKeeperApp) requireActivity().getApplication();
        mRepository = app.getRepository();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mRecyclerView = view.findViewById(R.id.recycler_view_notes);
        mEmptyStateView = view.findViewById(R.id.text_empty_state);

        mNoteAdapter = new NoteAdapter(this);

        StaggeredGridLayoutManager layoutManager =
                new StaggeredGridLayoutManager(GRID_SPAN_COUNT, StaggeredGridLayoutManager.VERTICAL);
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS);

        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.setAdapter(mNoteAdapter);
        mRecyclerView.setHasFixedSize(false);

        observeNotes();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Make sure FAB is visible when we return to the list
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showFab();
        }
    }

    /**
     * Sets up the LiveData observer based on the currently selected sort order.
     */
    private void observeNotes() {
        // Remove previous observers to avoid duplicates when sort changes
        mRepository.getAllNotes().removeObservers(getViewLifecycleOwner());
        mRepository.getAllNotesByCreatedDate().removeObservers(getViewLifecycleOwner());
        mRepository.getAllNotesSortedByTitle().removeObservers(getViewLifecycleOwner());

        Observer<List<Note>> noteObserver = new Observer<List<Note>>() {
            @Override
            public void onChanged(List<Note> notes) {
                if (notes == null || notes.isEmpty()) {
                    mEmptyStateView.setVisibility(View.VISIBLE);
                    mRecyclerView.setVisibility(View.GONE);
                } else {
                    mEmptyStateView.setVisibility(View.GONE);
                    mRecyclerView.setVisibility(View.VISIBLE);
                    mNoteAdapter.submitList(notes);
                }
            }
        };

        switch (mCurrentSortOrder) {
            case DATE_CREATED:
                mRepository.getAllNotesByCreatedDate().observe(getViewLifecycleOwner(), noteObserver);
                break;
            case TITLE:
                mRepository.getAllNotesSortedByTitle().observe(getViewLifecycleOwner(), noteObserver);
                break;
            case LAST_UPDATED:
            default:
                mRepository.getAllNotes().observe(getViewLifecycleOwner(), noteObserver);
                break;
        }
    }

    /**
     * Called from the Activity when the user picks a different sort option
     * from the overflow menu.
     */
    public void applySortOrder(@NonNull MainActivity.SortOrder sortOrder) {
        if (mCurrentSortOrder != sortOrder) {
            mCurrentSortOrder = sortOrder;
            observeNotes();
        }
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
        // TODO: show contextual action bar for multi-select / delete
    }
}
