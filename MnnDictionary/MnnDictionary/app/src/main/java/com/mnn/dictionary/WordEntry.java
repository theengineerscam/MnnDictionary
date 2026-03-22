package com.mnn.dictionary;

import java.io.Serializable;

public class WordEntry implements Serializable {
    public int id;
    public String hiragana;
    public String kanji;
    public String romaji;
    public String english;
    public String wordType;
    public String notes;
    public int lesson;

    /** Display the Japanese word: prefer kanji if available, else hiragana */
    public String getDisplayJapanese() {
        if (kanji != null && !kanji.trim().isEmpty()) return kanji;
        return hiragana;
    }

    /** Show reading below Japanese if kanji is present */
    public String getReading() {
        if (kanji != null && !kanji.trim().isEmpty()) return hiragana;
        return "";
    }

    public boolean hasNotes() {
        return notes != null && !notes.trim().isEmpty();
    }
}
