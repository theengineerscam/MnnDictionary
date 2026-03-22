package com.mnn.dictionary;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {

    public interface OnWordClickListener {
        void onWordClick(WordEntry word);
    }

    private List<WordEntry> words;
    private final OnWordClickListener listener;

    public WordAdapter(List<WordEntry> words, OnWordClickListener listener) {
        this.words = words;
        this.listener = listener;
    }

    public void updateData(List<WordEntry> newWords) {
        this.words = newWords;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_word, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        WordEntry word = words.get(position);
        holder.bind(word, listener);
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        private final TextView japaneseText;
        private final TextView readingText;
        private final TextView englishText;
        private final TextView wordTypeText;
        private final TextView lessonBadge;

        WordViewHolder(@NonNull View itemView) {
            super(itemView);
            japaneseText = itemView.findViewById(R.id.japaneseText);
            readingText  = itemView.findViewById(R.id.readingText);
            englishText  = itemView.findViewById(R.id.englishText);
            wordTypeText = itemView.findViewById(R.id.wordTypeText);
            lessonBadge  = itemView.findViewById(R.id.lessonBadge);
        }

        void bind(WordEntry word, OnWordClickListener listener) {
            japaneseText.setText(word.getDisplayJapanese());

            String reading = word.getReading();
            if (!reading.isEmpty()) {
                readingText.setVisibility(View.VISIBLE);
                readingText.setText(reading);
            } else {
                readingText.setVisibility(View.GONE);
            }

            englishText.setText(word.english);

            if (word.wordType != null && !word.wordType.isEmpty()) {
                wordTypeText.setVisibility(View.VISIBLE);
                wordTypeText.setText(word.wordType);
            } else {
                wordTypeText.setVisibility(View.GONE);
            }

            lessonBadge.setText("L" + word.lesson);

            itemView.setOnClickListener(v -> listener.onWordClick(word));
        }
    }
}
