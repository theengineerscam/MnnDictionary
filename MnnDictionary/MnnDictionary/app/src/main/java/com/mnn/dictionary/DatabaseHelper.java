package com.mnn.dictionary;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DB_NAME = "mnn_dictionary.db";
    private static DatabaseHelper instance;
    private SQLiteDatabase database;
    private final Context context;

    private DatabaseHelper(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context);
        }
        return instance;
    }

    public void openDatabase() throws IOException {
        File dbFile = context.getDatabasePath(DB_NAME);
        if (!dbFile.exists()) {
            copyDatabaseFromAssets(dbFile);
        }
        database = SQLiteDatabase.openDatabase(
                dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
    }

    private void copyDatabaseFromAssets(File destFile) throws IOException {
        destFile.getParentFile().mkdirs();
        InputStream in = context.getAssets().open(DB_NAME);
        OutputStream out = new FileOutputStream(destFile);
        byte[] buffer = new byte[4096];
        int length;
        while ((length = in.read(buffer)) > 0) {
            out.write(buffer, 0, length);
        }
        out.flush();
        out.close();
        in.close();
    }

    /**
     * Main search: searches hiragana, kanji, romaji, and English simultaneously.
     * Returns results ranked: exact match first, then starts-with, then contains.
     */
    public List<WordEntry> search(String query) {
        List<WordEntry> results = new ArrayList<>();
        if (database == null || query == null || query.trim().isEmpty()) return results;

        String q = query.trim().toLowerCase();
        String qOrig = query.trim();

        // Use UNION to combine exact, starts-with, contains — ordered by relevance
        String sql =
            // Exact matches (rank 1)
            "SELECT id, hiragana, kanji, romaji, english, word_type, notes, lesson, 1 AS rank " +
            "FROM vocabulary WHERE lower(hiragana)=? OR lower(kanji)=? OR lower(romaji)=? OR lower(english)=? " +
            "UNION " +
            // Starts-with matches (rank 2)
            "SELECT id, hiragana, kanji, romaji, english, word_type, notes, lesson, 2 AS rank " +
            "FROM vocabulary WHERE (lower(hiragana) LIKE ? OR lower(kanji) LIKE ? OR lower(romaji) LIKE ? OR lower(english) LIKE ?) " +
            "AND NOT (lower(hiragana)=? OR lower(kanji)=? OR lower(romaji)=? OR lower(english)=?) " +
            "UNION " +
            // Contains matches (rank 3)
            "SELECT id, hiragana, kanji, romaji, english, word_type, notes, lesson, 3 AS rank " +
            "FROM vocabulary WHERE (lower(hiragana) LIKE ? OR lower(kanji) LIKE ? OR lower(romaji) LIKE ? OR lower(english) LIKE ?) " +
            "AND NOT (lower(hiragana) LIKE ? OR lower(kanji) LIKE ? OR lower(romaji) LIKE ? OR lower(english) LIKE ?) " +
            "ORDER BY rank ASC, lesson ASC";

        String startsWith = q + "%";
        String contains   = "%" + q + "%";

        try {
            Cursor c = database.rawQuery(sql, new String[]{
                // exact
                q, q, q, q,
                // starts-with (and not exact)
                startsWith, startsWith, startsWith, startsWith, q, q, q, q,
                // contains (and not starts-with)
                contains, contains, contains, contains, startsWith, startsWith, startsWith, startsWith
            });

            while (c.moveToNext()) {
                WordEntry e = new WordEntry();
                e.id        = c.getInt(0);
                e.hiragana  = c.getString(1);
                e.kanji     = c.getString(2);
                e.romaji    = c.getString(3);
                e.english   = c.getString(4);
                e.wordType  = c.getString(5);
                e.notes     = c.getString(6);
                e.lesson    = c.getInt(7);
                results.add(e);
            }
            c.close();
        } catch (Exception ex) {
            Log.e(TAG, "Search error: " + ex.getMessage());
        }
        return results;
    }

    /**
     * Get grammar notes for a specific lesson.
     */
    public List<GrammarEntry> getGrammarForLesson(int lesson) {
        List<GrammarEntry> results = new ArrayList<>();
        if (database == null) return results;
        try {
            Cursor c = database.rawQuery(
                "SELECT pattern, explanation FROM grammar WHERE lesson=? ORDER BY id",
                new String[]{String.valueOf(lesson)});
            while (c.moveToNext()) {
                GrammarEntry g = new GrammarEntry();
                g.pattern     = c.getString(0);
                g.explanation = c.getString(1);
                results.add(g);
            }
            c.close();
        } catch (Exception ex) {
            Log.e(TAG, "Grammar error: " + ex.getMessage());
        }
        return results;
    }

    /**
     * Get all vocabulary for a given lesson.
     */
    public List<WordEntry> getVocabForLesson(int lesson) {
        List<WordEntry> results = new ArrayList<>();
        if (database == null) return results;
        try {
            Cursor c = database.rawQuery(
                "SELECT id, hiragana, kanji, romaji, english, word_type, notes, lesson FROM vocabulary WHERE lesson=? ORDER BY id",
                new String[]{String.valueOf(lesson)});
            while (c.moveToNext()) {
                WordEntry e = new WordEntry();
                e.id       = c.getInt(0);
                e.hiragana = c.getString(1);
                e.kanji    = c.getString(2);
                e.romaji   = c.getString(3);
                e.english  = c.getString(4);
                e.wordType = c.getString(5);
                e.notes    = c.getString(6);
                e.lesson   = c.getInt(7);
                results.add(e);
            }
            c.close();
        } catch (Exception ex) {
            Log.e(TAG, "Lesson vocab error: " + ex.getMessage());
        }
        return results;
    }

    public int getTotalWordCount() {
        if (database == null) return 0;
        try {
            Cursor c = database.rawQuery("SELECT COUNT(*) FROM vocabulary", null);
            if (c.moveToFirst()) { int count = c.getInt(0); c.close(); return count; }
            c.close();
        } catch (Exception ignored) {}
        return 0;
    }
}
