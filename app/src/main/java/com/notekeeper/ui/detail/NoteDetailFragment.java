package com.notekeeper.ui.detail;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.notekeeper.R;
import com.notekeeper.data.entity.Note;
import com.notekeeper.data.entity.Tag;
import com.notekeeper.ui.main.MainActivity;
import com.notekeeper.ui.tags.TagPickerDialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for creating and editing a note. When a note ID is provided
 * the fragment loads existing data; otherwise it starts with empty fields.
 */
public class NoteDetailFragment extends Fragment implements TagPickerDialogFragment.OnTagsSelectedListener {

    private static final String ARG_NOTE_ID = "arg_note_id";
    private static final long NEW_NOTE_ID = -1;

    private NoteDetailViewModel mViewModel;
    private EditText mTitleEditText;
    private EditText mContentEditText;
    private ImageButton mPinButton;
    private ImageButton mSaveButton;
    private ImageButton mDeleteButton;
    private ImageButton mTagButton;
    private ChipGroup mTagChipGroup;
    private View mColorPickerBar;

    private long mNoteId = NEW_NOTE_ID;
    private boolean mIsPinned = false;
    private String mSelectedColor = "#FFFFFF";
    private List<Long> mSelectedTagIds = new ArrayList<>();

    // Color options offered in the picker bar
    private static final String[] NOTE_COLORS = {
            "#FFFFFF", "#FFCDD2", "#F0F4C3", "#B3E5FC",
            "#D1C4E9", "#FFE0B2", "#C8E6C9", "#CFD8DC"
    };

    @NonNull
    public static NoteDetailFragment newInstance(long noteId) {
        NoteDetailFragment fragment = new NoteDetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_NOTE_ID, noteId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mNoteId = getArguments().getLong(ARG_NOTE_ID, NEW_NOTE_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mTitleEditText = view.findViewById(R.id.edit_text_title);
        mContentEditText = view.findViewById(R.id.edit_text_content);
        mPinButton = view.findViewById(R.id.button_pin);
        mSaveButton = view.findViewById(R.id.button_save);
        mDeleteButton = view.findViewById(R.id.button_delete);
        mTagButton = view.findViewById(R.id.button_tags);
        mTagChipGroup = view.findViewById(R.id.chip_group_tags);
        mColorPickerBar = view.findViewById(R.id.color_picker_bar);

        mViewModel = new ViewModelProvider(this).get(NoteDetailViewModel.class);

        setupColorPicker(view);
        setupClickListeners();

        if (mNoteId != NEW_NOTE_ID) {
            loadExistingNote();
        } else {
            mDeleteButton.setVisibility(View.GONE);
        }
    }

    /**
     * Loads the existing note from the database and populates the UI fields.
     */
    private void loadExistingNote() {
        mViewModel.loadNote(mNoteId);

        mViewModel.getNote().observe(getViewLifecycleOwner(), new Observer<Note>() {
            @Override
            public void onChanged(Note note) {
                if (note != null) {
                    mTitleEditText.setText(note.getMTitle());
                    mContentEditText.setText(note.getMContent());
                    mIsPinned = note.isMIsPinned();
                    mSelectedColor = note.getMColor();
                    updatePinIcon();
                }
            }
        });

        // Also observe tags assigned to this note
        mViewModel.getTagsForNote(mNoteId).observe(getViewLifecycleOwner(), new Observer<List<Tag>>() {
            @Override
            public void onChanged(List<Tag> tags) {
                if (tags != null) {
                    mSelectedTagIds.clear();
                    mTagChipGroup.removeAllViews();
                    for (Tag tag : tags) {
                        mSelectedTagIds.add(tag.getMId());
                        addTagChip(tag);
                    }
                }
            }
        });
    }

    private void setupClickListeners() {
        mPinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mIsPinned = !mIsPinned;
                updatePinIcon();
            }
        });

        mSaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        mDeleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteNote();
            }
        });

        mTagButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTagPicker();
            }
        });
    }

    /**
     * Inflates color circles in the picker bar and attaches selection listeners.
     */
    private void setupColorPicker(@NonNull View root) {
        // Colors are represented as small clickable views inside a horizontal LinearLayout
        // For now the color picker bar is a single view; individual color views
        // would be inflated programmatically in a real implementation
        // TODO: inflate individual color circle views from a dedicated layout
    }

    private void updatePinIcon() {
        if (mPinButton != null) {
            mPinButton.setImageResource(
                    mIsPinned ? android.R.drawable.btn_star_big_on
                              : android.R.drawable.btn_star_big_off
            );
        }
    }

    /**
     * Validates input and delegates the save to the ViewModel.
     */
    private void saveNote() {
        String title = mTitleEditText.getText().toString().trim();
        String content = mContentEditText.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            mTitleEditText.setError(getString(R.string.error_title_required));
            mTitleEditText.requestFocus();
            return;
        }

        long now = System.currentTimeMillis();

        if (mNoteId == NEW_NOTE_ID) {
            Note newNote = new Note.Builder()
                    .setTitle(title)
                    .setContent(content)
                    .setColor(mSelectedColor)
                    .setPinned(mIsPinned)
                    .setCreatedAt(now)
                    .setUpdatedAt(now)
                    .build();

            mViewModel.insertNote(newNote, new NoteDetailViewModel.OnNoteSavedCallback() {
                @Override
                public void onSaved(long noteId) {
                    // After insertion, associate selected tags
                    if (!mSelectedTagIds.isEmpty()) {
                        mViewModel.setTagsForNote(noteId, mSelectedTagIds);
                    }
                }
            });
        } else {
            Note updatedNote = new Note.Builder()
                    .setId(mNoteId)
                    .setTitle(title)
                    .setContent(content)
                    .setColor(mSelectedColor)
                    .setPinned(mIsPinned)
                    .setUpdatedAt(now)
                    .build();

            mViewModel.updateNote(updatedNote);
            mViewModel.setTagsForNote(mNoteId, mSelectedTagIds);
        }

        Toast.makeText(requireContext(), R.string.note_saved, Toast.LENGTH_SHORT).show();
        navigateBack();
    }

    private void deleteNote() {
        if (mNoteId != NEW_NOTE_ID) {
            mViewModel.deleteNoteById(mNoteId);
            Toast.makeText(requireContext(), R.string.note_deleted, Toast.LENGTH_SHORT).show();
        }
        navigateBack();
    }

    private void navigateBack() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showFab();
            }
        }
    }

    private void openTagPicker() {
        TagPickerDialogFragment dialog = TagPickerDialogFragment.newInstance(
                new ArrayList<>(mSelectedTagIds));
        dialog.setOnTagsSelectedListener(this);
        dialog.show(getChildFragmentManager(), "tag_picker");
    }

    /**
     * Adds a visual Chip representing a tag to the chip group.
     */
    private void addTagChip(@NonNull Tag tag) {
        Chip chip = new Chip(requireContext());
        chip.setText(tag.getMName());
        chip.setCloseIconVisible(true);
        chip.setTag(tag.getMId());
        chip.setOnCloseIconClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long tagId = (long) v.getTag();
                mSelectedTagIds.remove(tagId);
                mTagChipGroup.removeView(chip);
            }
        });
        mTagChipGroup.addView(chip);
    }

    // ---- TagPickerDialogFragment.OnTagsSelectedListener ----

    @Override
    public void onTagsSelected(@NonNull List<Tag> selectedTags) {
        mSelectedTagIds.clear();
        mTagChipGroup.removeAllViews();
        for (Tag tag : selectedTags) {
            mSelectedTagIds.add(tag.getMId());
            addTagChip(tag);
        }
    }
}
