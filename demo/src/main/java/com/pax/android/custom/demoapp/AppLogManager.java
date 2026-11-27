package com.pax.android.custom.demoapp;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * A simple demo implementation of the app's own log collection.
 * The log file is a plain text file, each line begins with
 * "yyyy-MM-dd HH:mm:ss" so that entries can be filtered by date range.
 *
 * You can replace it with your own log implementation.
 */
public class AppLogManager {
    private static final String TAG = AppLogManager.class.getSimpleName();
    private static final String APP_LOG_FILE_NAME = "app_operation_log.txt";
    private static final String LOG_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    // Date format used in beginDate/endDate from SDK (e.g. "2026-07-03")
    private static final String DATE_ONLY_FORMAT = "yyyy-MM-dd";
    private static final String LOG_MESSAGE = "Operation the SDK.";

    /**
     * Append an operation log entry to the app log file.
     * @return the log line text that was written
     */
    public static String appendLog(Context context) {
        String timestamp = new SimpleDateFormat(LOG_DATE_FORMAT, Locale.US).format(new Date());
        String logLine = timestamp + ": " + LOG_MESSAGE;
        try (FileOutputStream fos = context.openFileOutput(APP_LOG_FILE_NAME, Context.MODE_APPEND);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write(logLine + "\n");
            Log.w(TAG, "App log appended: " + logLine);
        } catch (IOException e) {
            Log.e(TAG, "Failed to append app log", e);
        }
        return logLine;
    }

    /**
     * Get the app log file.
     */
    public static File getLogFile(Context context) {
        return new File(context.getFilesDir(), APP_LOG_FILE_NAME);
    }

    /**
     * Filter log entries by date range, write filtered content to a copy file,
     * and return the copy file. If no log entries match the date range (or the
     * log file does not exist), a copy file with a "no data" marker line is
     * created instead, so the platform gets an explicit feedback.
     * Returns null only when the copy file cannot be created (IO failure).
     *
     * @param context   Android context
     * @param beginDate begin date string (e.g. "2026-07-03"), inclusive
     * @param endDate   end date string (e.g. "2026-08-05"), inclusive
     * @return the copy file containing filtered logs, the no-data copy file, or null on IO failure
     */
    public static File createFilteredLogCopy(Context context, String beginDate, String endDate) {
        File originalFile = getLogFile(context);
        if (!originalFile.exists()) {
            Log.w(TAG, "App log file does not exist");
        }

        SimpleDateFormat logDateFormat = new SimpleDateFormat(LOG_DATE_FORMAT, Locale.US);
        SimpleDateFormat dateOnlyFormat = new SimpleDateFormat(DATE_ONLY_FORMAT, Locale.US);

        Date begin = null;
        Date end = null;
        try {
            if (beginDate != null && !beginDate.isEmpty()) {
                begin = dateOnlyFormat.parse(beginDate);
            }
        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse beginDate: " + beginDate, e);
        }
        try {
            if (endDate != null && !endDate.isEmpty()) {
                end = dateOnlyFormat.parse(endDate);
                // Set end date to end of day (23:59:59)
                if (end != null) {
                    end = new Date(end.getTime() + 24 * 60 * 60 * 1000 - 1);
                }
            }
        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse endDate: " + endDate, e);
        }

        StringBuilder filteredContent = new StringBuilder();
        if (originalFile.exists()) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(originalFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    // Parse the date from the log line (format: "yyyy-MM-dd HH:mm:ss: ...")
                    if (line.length() >= LOG_DATE_FORMAT.length()) {
                        String dateStr = line.substring(0, LOG_DATE_FORMAT.length());
                        try {
                            Date logDate = logDateFormat.parse(dateStr);
                            if (logDate != null && isDateInRange(logDate, begin, end)) {
                                filteredContent.append(line).append("\n");
                            }
                        } catch (ParseException e) {
                            // Skip lines that don't match the expected format
                            Log.w(TAG, "Skipping line with unparseable date: " + line);
                        }
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Failed to read app log for filtering", e);
                return null;
            }
        }

        if (filteredContent.length() == 0) {
            Log.w(TAG, "No log entries found in the date range, create a no-data copy file instead");
            filteredContent.append("no data in [")
                    .append(beginDate != null ? beginDate : "null")
                    .append(" ~ ")
                    .append(endDate != null ? endDate : "null")
                    .append("]\n");
        }

        // Write filtered content to a copy file
        String copyFileName = APP_LOG_FILE_NAME.replace(".txt", "_upload_copy.txt");
        File copyFile = new File(context.getFilesDir(), copyFileName);
        try (FileOutputStream fos = new FileOutputStream(copyFile);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write(filteredContent.toString());
            Log.w(TAG, "Filtered log copy created: " + copyFile.getAbsolutePath());
        } catch (IOException e) {
            Log.e(TAG, "Failed to create filtered log copy", e);
            return null;
        }

        return copyFile;
    }

    /**
     * Delete the filtered log copy file after upload.
     */
    public static void deleteFilteredLogCopy(Context context) {
        String copyFileName = APP_LOG_FILE_NAME.replace(".txt", "_upload_copy.txt");
        File copyFile = new File(context.getFilesDir(), copyFileName);
        if (copyFile.exists()) {
            if (copyFile.delete()) {
                Log.w(TAG, "Filtered log copy deleted");
            } else {
                Log.w(TAG, "Failed to delete filtered log copy");
            }
        }
    }

    private static boolean isDateInRange(Date date, Date begin, Date end) {
        if (begin != null && date.before(begin)) {
            return false;
        }
        if (end != null && date.after(end)) {
            return false;
        }
        return true;
    }
}
