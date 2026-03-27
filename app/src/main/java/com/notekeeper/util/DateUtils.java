package com.notekeeper.util;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for formatting timestamps into human-readable strings.
 * Provides both relative ("5 min ago") and absolute ("Mar 15, 2024")
 * formats depending on how recent the date is.
 */
public final class DateUtils {

    private static final SimpleDateFormat FORMAT_TIME =
            new SimpleDateFormat("h:mm a", Locale.getDefault());
    private static final SimpleDateFormat FORMAT_DATE_SHORT =
            new SimpleDateFormat("MMM d", Locale.getDefault());
    private static final SimpleDateFormat FORMAT_DATE_FULL =
            new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
    private static final SimpleDateFormat FORMAT_DATE_TIME =
            new SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault());

    private DateUtils() {
        // Prevent instantiation
    }

    /**
     * Formats a timestamp into a relative description:
     * <ul>
     *   <li>Under 1 minute: "Just now"</li>
     *   <li>Under 1 hour: "X min ago"</li>
     *   <li>Today: time only ("3:45 PM")</li>
     *   <li>This year: month and day ("Mar 15")</li>
     *   <li>Older: full date ("Mar 15, 2023")</li>
     * </ul>
     */
    @NonNull
    public static String formatRelativeDate(long timestampMillis) {
        long now = System.currentTimeMillis();
        long diffMillis = now - timestampMillis;

        if (diffMillis < 0) {
            // Future date, just show the absolute time
            return FORMAT_DATE_TIME.format(new Date(timestampMillis));
        }

        long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
        long diffHours = TimeUnit.MILLISECONDS.toHours(diffMillis);

        if (diffMinutes < 1) {
            return "Just now";
        } else if (diffMinutes < 60) {
            return diffMinutes + " min ago";
        } else if (isToday(timestampMillis)) {
            return FORMAT_TIME.format(new Date(timestampMillis));
        } else if (isThisYear(timestampMillis)) {
            return FORMAT_DATE_SHORT.format(new Date(timestampMillis));
        } else {
            return FORMAT_DATE_FULL.format(new Date(timestampMillis));
        }
    }

    /**
     * Returns the full formatted date and time string for display
     * in detail views where the exact timestamp matters.
     */
    @NonNull
    public static String formatFullDateTime(long timestampMillis) {
        return FORMAT_DATE_TIME.format(new Date(timestampMillis));
    }

    /**
     * Checks whether a given timestamp falls on today's calendar date.
     */
    private static boolean isToday(long timestampMillis) {
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(timestampMillis);

        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
                && now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * Checks whether a given timestamp falls within the current calendar year.
     */
    private static boolean isThisYear(long timestampMillis) {
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(timestampMillis);

        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR);
    }
}
