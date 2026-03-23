package com.notekeeper.ui.tags;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.Observer;

import com.notekeeper.NoteKeeperApp;
import com.notekeeper.R;
import com.notekeeper.data.entity.Tag;
import com.notekeeper.data.repository.NoteRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Dialog that presents a list of all available tags with checkboxes,
 * allowing the user to select which tags to associate with a note.
 * Also provides a field to create a new tag inline.
 */
public class TagPickerDialogFragment extends DialogFragment {

    private static final String ARG_SELECTED_TAG_IDS = "arg_selected_tag_ids";

    private NoteRepository mRepository;
    private LinearLayout mTagListContainer;
    private EditText mNewTagInput;
    private Button mAddTagButton;
    private OnTagsSelectedListener mListener;

    private final Set<Long> mSelectedIds = new HashSet<>();
    private List<Tag> mAllTags = new ArrayList<>();

    /**
     * Callback interface delivered to the hosting fragment when the user
     * confirms their tag selection.
     */
    public interface OnTagsSelectedListener {
        void onTagsSelected(@NonNull List<Tag> selectedTags);
    }

    @NonNull
    public static TagPickerDialogFragment newInstance(@NonNull ArrayList<Long> selectedTagIds) {
        TagPickerDialogFragment fragment = new TagPickerDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SELECTED_TAG_IDS, selectedTagIds);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnTagsSelectedListener(@Nullable OnTagsSelectedListener listener) {
        mListener = listener;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NoteKeeperApp app = (NoteKeeperApp) requireActivity().getApplication();
        mRepository = app.getRepository();

        if (getArguments() != null) {
            ArrayList<Long> ids = (ArrayList<Long>) getArguments().getSerializable(ARG_SELECTED_TAG_IDS);
            if (ids != null) {
                mSelectedIds.addAll(ids);
            }
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_tag_picker, null);

        mTagListContainer = dialogView.findViewById(R.id.tag_list_container);
        mNewTagInput = dialogView.findViewById(R.id.edit_text_new_tag);
        mAddTagButton = dialogView.findViewById(R.id.button_add_tag);

        mAddTagButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createNewTag();
            }
        });

        // Observe all tags and rebuild the checkbox list whenever they change
        mRepository.getAllTags().observe(this, new Observer<List<Tag>>() {
            @Override
            public void onChanged(List<Tag> tags) {
                mAllTags = tags != null ? tags : new ArrayList<>();
                rebuildTagCheckboxes();
            }
        });

        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.select_tags)
                .setView(dialogView)
                .setPositiveButton(R.string.done, (dialog, which) -> {
                    deliverSelectedTags();
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
    }

    /**
     * Clears and re-creates a CheckBox for every tag in the database,
     * pre-checking any that are in the selected set.
     */
    private void rebuildTagCheckboxes() {
        mTagListContainer.removeAllViews();

        for (final Tag tag : mAllTags) {
            CheckBox checkBox = new CheckBox(requireContext());
            checkBox.setText(tag.getMName());
            checkBox.setChecked(mSelectedIds.contains(tag.getMId()));
            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        mSelectedIds.add(tag.getMId());
                    } else {
                        mSelectedIds.remove(tag.getMId());
                    }
                }
            });
            mTagListContainer.addView(checkBox);
        }
    }

    /**
     * Creates a new tag from the inline text field and adds it to the database.
     */
    private void createNewTag() {
        String tagName = mNewTagInput.getText().toString().trim();
        if (TextUtils.isEmpty(tagName)) {
            mNewTagInput.setError(getString(R.string.error_tag_name_required));
            return;
        }

        // Default color for user-created tags
        Tag newTag = new Tag(0, tagName, "#757575");
        mRepository.insertTag(newTag);

        mNewTagInput.setText("");
        Toast.makeText(requireContext(), R.string.tag_created, Toast.LENGTH_SHORT).show();
    }

    /**
     * Builds a list of fully hydrated Tag objects from the selected IDs
     * and delivers them to the listener.
     */
    private void deliverSelectedTags() {
        if (mListener == null) {
            return;
        }

        List<Tag> selected = new ArrayList<>();
        for (Tag tag : mAllTags) {
            if (mSelectedIds.contains(tag.getMId())) {
                selected.add(tag);
            }
        }
        mListener.onTagsSelected(selected);
    }
}
