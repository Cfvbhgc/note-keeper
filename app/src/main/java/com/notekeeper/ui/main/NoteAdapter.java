package com.notekeeper.ui.main;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.notekeeper.R;
import com.notekeeper.data.entity.Note;
import com.notekeeper.util.DateUtils;

/**
 * RecyclerView adapter for displaying notes in a staggered grid.
 * Uses ListAdapter with DiffUtil for efficient updates. Click events
 * are dispatched through the {@link OnNoteClickListener} callback interface.
 */
public class NoteAdapter extends ListAdapter<Note, NoteAdapter.NoteViewHolder> {

    private final OnNoteClickListener mListener;

    /**
     * Callback interface for note item interactions. Follows the
     * traditional Android pattern of using an interface rather than
     * a lambda so that the contract is explicit and testable.
     */
    public interface OnNoteClickListener {
        void onNoteClick(@NonNull Note note);
        void onNoteLongClick(@NonNull Note note);
    }

    private static final DiffUtil.ItemCallback<Note> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Note>() {
                @Override
                public boolean areItemsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
                    return oldItem.getMId() == newItem.getMId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
                    return oldItem.getMTitle().equals(newItem.getMTitle())
                            && String.valueOf(oldItem.getMContent()).equals(String.valueOf(newItem.getMContent()))
                            && oldItem.getMColor().equals(newItem.getMColor())
                            && oldItem.isMIsPinned() == newItem.isMIsPinned()
                            && oldItem.getMUpdatedAt() == newItem.getMUpdatedAt();
                }
            };

    public NoteAdapter(@NonNull OnNoteClickListener listener) {
        super(DIFF_CALLBACK);
        mListener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note currentNote = getItem(position);
        holder.bind(currentNote);
    }

    /**
     * ViewHolder for a single note card. Binds title, content preview,
     * timestamp, pin icon, and background color from the Note entity.
     */
    class NoteViewHolder extends RecyclerView.ViewHolder {

        private final CardView mCardView;
        private final TextView mTitleTextView;
        private final TextView mContentPreviewTextView;
        private final TextView mDateTextView;
        private final ImageView mPinIcon;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            mCardView = itemView.findViewById(R.id.card_note);
            mTitleTextView = itemView.findViewById(R.id.text_note_title);
            mContentPreviewTextView = itemView.findViewById(R.id.text_note_content_preview);
            mDateTextView = itemView.findViewById(R.id.text_note_date);
            mPinIcon = itemView.findViewById(R.id.icon_pin);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        mListener.onNoteClick(getItem(pos));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int pos = getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        mListener.onNoteLongClick(getItem(pos));
                        return true;
                    }
                    return false;
                }
            });
        }

        void bind(@NonNull Note note) {
            mTitleTextView.setText(note.getMTitle());

            String content = note.getMContent();
            if (content != null && !content.isEmpty()) {
                mContentPreviewTextView.setVisibility(View.VISIBLE);
                // Show a truncated preview — three lines max is handled by XML
                mContentPreviewTextView.setText(content);
            } else {
                mContentPreviewTextView.setVisibility(View.GONE);
            }

            mDateTextView.setText(DateUtils.formatRelativeDate(note.getMUpdatedAt()));
            mPinIcon.setVisibility(note.isMIsPinned() ? View.VISIBLE : View.GONE);

            try {
                mCardView.setCardBackgroundColor(Color.parseColor(note.getMColor()));
            } catch (IllegalArgumentException e) {
                // Fallback if the stored color string is somehow invalid
                mCardView.setCardBackgroundColor(Color.WHITE);
            }
        }
    }
}
