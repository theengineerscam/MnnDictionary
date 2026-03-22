package com.mnn.dictionary;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

public class WordDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        WordEntry word = (WordEntry) getIntent().getSerializableExtra("word");
        if (word == null) { finish(); return; }

        // Japanese (large)
        TextView japaneseView = findViewById(R.id.detailJapanese);
        japaneseView.setText(word.getDisplayJapanese());

        // Reading (hiragana below kanji)
        TextView readingView = findViewById(R.id.detailReading);
        String reading = word.getReading();
        if (!reading.isEmpty()) {
            readingView.setVisibility(View.VISIBLE);
            readingView.setText(reading);
        } else {
            readingView.setVisibility(View.GONE);
        }

        // Romaji
        TextView romajiView = findViewById(R.id.detailRomaji);
        if (word.romaji != null && !word.romaji.isEmpty()) {
            romajiView.setVisibility(View.VISIBLE);
            romajiView.setText(word.romaji);
        } else {
            romajiView.setVisibility(View.GONE);
        }

        // English translation
        TextView englishView = findViewById(R.id.detailEnglish);
        englishView.setText(word.english);

        // Word type
        TextView typeView = findViewById(R.id.detailWordType);
        if (word.wordType != null && !word.wordType.isEmpty()) {
            typeView.setVisibility(View.VISIBLE);
            typeView.setText(word.wordType);
        } else {
            typeView.setVisibility(View.GONE);
        }

        // Lesson
        TextView lessonView = findViewById(R.id.detailLesson);
        lessonView.setText("Minna no Nihongo I — Lesson " + word.lesson);

        // Usage notes
        LinearLayout notesSection = findViewById(R.id.notesSection);
        TextView notesText = findViewById(R.id.detailNotes);
        if (word.hasNotes()) {
            notesSection.setVisibility(View.VISIBLE);
            notesText.setText(word.notes);
        } else {
            notesSection.setVisibility(View.GONE);
        }

        // Grammar notes for this lesson
        LinearLayout grammarSection = findViewById(R.id.grammarSection);
        LinearLayout grammarContainer = findViewById(R.id.grammarContainer);

        List<GrammarEntry> grammarList = DatabaseHelper.getInstance(this)
                .getGrammarForLesson(word.lesson);

        if (!grammarList.isEmpty()) {
            grammarSection.setVisibility(View.VISIBLE);
            grammarContainer.removeAllViews();
            for (GrammarEntry g : grammarList) {
                View grammarItem = getLayoutInflater().inflate(
                        R.layout.item_grammar, grammarContainer, false);
                ((TextView) grammarItem.findViewById(R.id.grammarPattern)).setText(g.pattern);
                ((TextView) grammarItem.findViewById(R.id.grammarExplanation)).setText(g.explanation);
                grammarContainer.addView(grammarItem);
            }
        } else {
            grammarSection.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
