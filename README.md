# NoteKeeper

A modern Android note-taking application built with Java, Room, and Material Design. Supports creating, editing, and organizing notes with tags, full-text search, and a dark/light theme toggle.

## Features

- **Create & Edit Notes** -- Rich text editing with title and content fields
- **Color-Coded Notes** -- Assign background colors to visually categorize notes
- **Pin Important Notes** -- Pinned notes always appear at the top of the list
- **Tags** -- Organize notes with reusable tags (many-to-many relationship)
- **Search** -- Full-text search across note titles and content
- **Sort Options** -- Sort by last updated, date created, or title
- **Dark Theme** -- Toggle between light and dark modes with persistent preference
- **Staggered Grid** -- Notes displayed in a Pinterest-style staggered grid layout

## Screenshots

*Screenshots will be added after the first release build.*

## Tech Stack

- **Language:** Java 17
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room Persistence Library (SQLite)
- **UI Components:** Material Design Components, RecyclerView, CardView, ChipGroup
- **Async:** LiveData + Transformations for reactive data binding
- **Navigation:** Fragment transactions with backstack management
- **Theme:** DayNight theme with AppCompatDelegate

## Project Structure

```
app/src/main/java/com/notekeeper/
├── NoteKeeperApp.java              # Application class
├── data/
│   ├── db/
│   │   ├── NoteDatabase.java       # Room database singleton
│   │   ├── NoteDao.java            # Note data access object
│   │   └── TagDao.java             # Tag data access object
│   ├── entity/
│   │   ├── Note.java               # Note entity (Builder pattern)
│   │   ├── Tag.java                # Tag entity
│   │   ├── NoteTagCrossRef.java    # Junction table entity
│   │   └── NoteWithTags.java       # Room relation
│   └── repository/
│       └── NoteRepository.java     # Repository layer
├── ui/
│   ├── main/
│   │   ├── MainActivity.java       # Host activity
│   │   ├── NoteListFragment.java   # Note grid fragment
│   │   └── NoteAdapter.java        # RecyclerView adapter
│   ├── detail/
│   │   ├── NoteDetailFragment.java # Create/edit note
│   │   └── NoteDetailViewModel.java
│   ├── search/
│   │   ├── SearchFragment.java     # Search screen
│   │   └── SearchViewModel.java
│   └── tags/
│       └── TagPickerDialogFragment.java
└── util/
    ├── ThemeHelper.java            # Dark/light theme manager
    └── DateUtils.java              # Date formatting utilities
```

## Getting Started

1. Clone the repository
2. Open the project in Android Studio (Hedgehog or newer recommended)
3. Sync Gradle and run on an emulator or physical device (API 24+)

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Min SDK 24 (Android 7.0)

## License

This project is available under the MIT License.
