package com.mnn.dictionary;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements WordAdapter.OnWordClickListener {

    private EditText searchInput;
    private ImageButton clearButton;
    private RecyclerView recyclerView;
    private WordAdapter adapter;
    private TextView resultCountText;
    private LinearLayout emptyState;
    private LinearLayout hintState;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput    = findViewById(R.id.searchInput);
        clearButton    = findViewById(R.id.clearButton);
        recyclerView   = findViewById(R.id.recyclerView);
        resultCountText = findViewById(R.id.resultCountText);
        emptyState     = findViewById(R.id.emptyState);
        hintState      = findViewById(R.id.hintState);

        adapter = new WordAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Show hint by default
        showHint();

        // Live search with 200ms debounce
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearButton.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (searchRunnable != null) mainHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> performSearch(s.toString());
                mainHandler.postDelayed(searchRunnable, 200);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchInput.getText().toString());
                return true;
            }
            return false;
        });

        clearButton.setOnClickListener(v -> {
            searchInput.setText("");
            showHint();
        });
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            showHint();
            return;
        }
        executor.execute(() -> {
            List<WordEntry> results = DatabaseHelper.getInstance(this).search(query);
            mainHandler.post(() -> updateResults(results, query));
        });
    }

    private void updateResults(List<WordEntry> results, String query) {
        hintState.setVisibility(View.GONE);
        if (results.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            resultCountText.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            resultCountText.setVisibility(View.VISIBLE);
            resultCountText.setText(results.size() + (results.size() == 1 ? " result" : " results"));
            adapter.updateData(results);
        }
    }

    private void showHint() {
        recyclerView.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        resultCountText.setVisibility(View.GONE);
        hintState.setVisibility(View.VISIBLE);
        adapter.updateData(new ArrayList<>());
    }

    @Override
    public void onWordClick(WordEntry word) {
        Intent intent = new Intent(this, WordDetailActivity.class);
        intent.putExtra("word", word);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
