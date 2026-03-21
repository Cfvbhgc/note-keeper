package com.notekeeper.ui.main;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.notekeeper.R;
import com.notekeeper.ui.detail.NoteDetailFragment;
import com.notekeeper.ui.search.SearchFragment;
import com.notekeeper.util.ThemeHelper;

/**
 * Main entry point of the application. Hosts the toolbar, FAB, and
 * swaps fragments for the note list, detail, and search screens.
 */
public class MainActivity extends AppCompatActivity {

    private ThemeHelper mThemeHelper;
    private FloatingActionButton mFab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mThemeHelper = new ThemeHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        mFab = findViewById(R.id.fab_add_note);
        mFab.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                openNoteDetail(-1);
            }
        });

        // Only load the default fragment on a fresh start
        if (savedInstanceState == null) {
            loadFragment(new NoteListFragment(), false);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_search) {
            loadFragment(new SearchFragment(), true);
            return true;
        } else if (id == R.id.action_toggle_theme) {
            mThemeHelper.toggleTheme();
            recreate();
            return true;
        } else if (id == R.id.action_sort_date) {
            notifySortChanged(SortOrder.DATE_CREATED);
            return true;
        } else if (id == R.id.action_sort_title) {
            notifySortChanged(SortOrder.TITLE);
            return true;
        } else if (id == R.id.action_sort_updated) {
            notifySortChanged(SortOrder.LAST_UPDATED);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Opens the note detail screen for a given note ID. Pass -1 to
     * create a brand new note.
     */
    public void openNoteDetail(long noteId) {
        NoteDetailFragment fragment = NoteDetailFragment.newInstance(noteId);
        loadFragment(fragment, true);
        mFab.hide();
    }

    /**
     * Convenience method to swap the currently displayed fragment.
     */
    public void loadFragment(@NonNull Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out,
                        android.R.anim.fade_in,
                        android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(null);
        }

        transaction.commit();
    }

    /**
     * Re-shows the FAB when returning to the list from detail/search screens.
     */
    public void showFab() {
        if (mFab != null) {
            mFab.show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Ensure FAB is visible when navigating back to the list
        showFab();
    }

    /**
     * Notifies the currently displayed NoteListFragment of a sort order change.
     */
    private void notifySortChanged(@NonNull SortOrder sortOrder) {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof NoteListFragment) {
            ((NoteListFragment) current).applySortOrder(sortOrder);
        }
    }

    /**
     * Enumeration of available sort orders for the note list.
     */
    public enum SortOrder {
        LAST_UPDATED,
        DATE_CREATED,
        TITLE
    }
}
