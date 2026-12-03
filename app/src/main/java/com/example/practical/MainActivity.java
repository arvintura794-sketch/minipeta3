package com.example.practical;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private MaterialButton btnSearchArticle;
    private RecyclerView rvResources;
    private BottomNavigationView bottomNav;
    private View headerCard;

    private ArticleAdapter adapter;
    private final List<Article> allArticles = new ArrayList<>();
    private final List<Article> displayedArticles = new ArrayList<>();

    public static class Article {
        private final String title;
        private final String sourceMeta;
        private final String savedFrom;
        private final String url;
        private final String keywords;

        public Article(String title, String sourceMeta, String savedFrom, String url, String keywords) {
            this.title = title;
            this.sourceMeta = sourceMeta;
            this.savedFrom = savedFrom;
            this.url = url;
            this.keywords = keywords;
        }

        public String getTitle() { return title; }
        public String getSourceMeta() { return sourceMeta; }
        public String getSavedFrom() { return savedFrom; }
        public String getUrl() { return url; }
        public String getKeywords() { return keywords; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        headerCard = findViewById(R.id.headerCard);
        etSearch = findViewById(R.id.etSearch);
        btnSearchArticle = findViewById(R.id.btnSearchArticle);
        rvResources = findViewById(R.id.rvResources);
        bottomNav = findViewById(R.id.bottomNav);

        populateSampleData();

        adapter = new ArticleAdapter(displayedArticles);
        rvResources.setLayoutManager(new LinearLayoutManager(this));
        rvResources.setAdapter(adapter);

        if (headerCard != null) {
            headerCard.setOnClickListener(v ->
                    Toast.makeText(MainActivity.this, "Academic Search Engine", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnSearchArticle != null) {
            btnSearchArticle.setOnClickListener(v -> {
                filterArticles();
                String query = etSearch != null ? etSearch.getText().toString().trim() : "";
                if (!query.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Found " + displayedArticles.size() + " article(s) for \"" + query + "\"", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Showing all " + displayedArticles.size() + " articles", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterArticles();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    Toast.makeText(MainActivity.this, "Home selected", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (itemId == R.id.nav_saved) {
                    Toast.makeText(MainActivity.this, "Saved selected", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (itemId == R.id.nav_settings) {
                    Toast.makeText(MainActivity.this, "Settings selected", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
        }
    }

    private void populateSampleData() {
        allArticles.add(new Article(
                "Princeton Review names University of Illinois top party school in the U.S.",
                "chicagotribune.com · Today",
                "Saved from Dan Turro's post",
                "https://www.chicagotribune.com",
                "college university Illinois news campus education review"
        ));
        allArticles.add(new Article(
                "Jetpack Compose Performance Optimization Guidelines",
                "developer.android.com · Yesterday",
                "Saved from Android Dev Feed",
                "https://developer.android.com/jetpack/compose",
                "android compose ui performance kotlin mobile code dev programming"
        ));
        allArticles.add(new Article(
                "Understanding Modern Android Architecture and State Management",
                "medium.com/androiddevelopers · 3 days ago",
                "Saved from Tech Digest",
                "https://medium.com",
                "android architecture viewmodel coroutines state software design"
        ));
        allArticles.add(new Article(
                "Deep Learning Applications in Autonomous Systems & Robotics",
                "arxiv.org · 5 days ago",
                "Saved from AI Research Hub",
                "https://arxiv.org",
                "ai artificial intelligence robotics neural networks deep learning paper research"
        ));
        allArticles.add(new Article(
                "CRISPR Gene Editing Technology Advances in Modern Medicine",
                "nature.com · 1 week ago",
                "Saved from Science Weekly",
                "https://www.nature.com",
                "biology medicine gene editing crispr health genetics science"
        ));
        allArticles.add(new Article(
                "Quantum Computing Essentials & Post-Quantum Cryptography",
                "ieee.org · 2 weeks ago",
                "Saved from Physics Today",
                "https://www.ieee.org",
                "quantum physics computing security cryptography algorithms tech"
        ));
        allArticles.add(new Article(
                "Global Economic Trends & Inflation Impact Analysis",
                "economist.com · 3 weeks ago",
                "Saved from World Finance",
                "https://www.economist.com",
                "economy finance business global markets trade inflation analysis"
        ));

        displayedArticles.clear();
        displayedArticles.addAll(allArticles);
    }

    private void filterArticles() {
        String rawQuery = etSearch != null ? etSearch.getText().toString().trim() : "";
        displayedArticles.clear();

        if (rawQuery.isEmpty()) {
            displayedArticles.addAll(allArticles);
        } else {
            String[] tokens = rawQuery.toLowerCase().split("\\s+");
            for (Article article : allArticles) {
                String fullSearchableContent = (article.getTitle() + " " +
                        article.getSourceMeta() + " " +
                        article.getSavedFrom() + " " +
                        article.getUrl() + " " +
                        article.getKeywords()).toLowerCase();

                boolean match = false;
                for (String token : tokens) {
                    if (token.length() > 0 && fullSearchableContent.contains(token)) {
                        match = true;
                        break;
                    }
                }
                if (match) {
                    displayedArticles.add(article);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private static class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.ViewHolder> {

        private final List<Article> articles;

        public ArticleAdapter(List<Article> articles) {
            this.articles = articles;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_saved_bookmark, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Article article = articles.get(position);
            holder.tvArticleTitle.setText(article.getTitle());
            holder.tvSourceMeta.setText(article.getSourceMeta());
            holder.tvSavedFrom.setText(article.getSavedFrom());
            if (holder.tvArticleUrl != null) {
                holder.tvArticleUrl.setText(article.getUrl());
            }

            View.OnClickListener openUrlListener = v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(article.getUrl()));
                    v.getContext().startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(v.getContext(), "Opening: " + article.getUrl(), Toast.LENGTH_SHORT).show();
                }
            };

            holder.itemView.setOnClickListener(openUrlListener);
            holder.tvArticleTitle.setOnClickListener(openUrlListener);
            if (holder.tvArticleUrl != null) {
                holder.tvArticleUrl.setOnClickListener(openUrlListener);
            }

            if (holder.btnShare != null) {
                holder.btnShare.setOnClickListener(v -> {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, article.getTitle());
                    shareIntent.putExtra(Intent.EXTRA_TEXT, article.getTitle() + "\n" + article.getUrl());
                    v.getContext().startActivity(Intent.createChooser(shareIntent, "Share Link"));
                });
            }
        }

        @Override
        public int getItemCount() {
            return articles.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvArticleTitle;
            TextView tvArticleUrl;
            TextView tvSourceMeta;
            TextView tvSavedFrom;
            View btnShare;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvArticleTitle = itemView.findViewById(R.id.tvArticleTitle);
                tvArticleUrl = itemView.findViewById(R.id.tvArticleUrl);
                tvSourceMeta = itemView.findViewById(R.id.tvSourceMeta);
                tvSavedFrom = itemView.findViewById(R.id.tvSavedFrom);
                btnShare = itemView.findViewById(R.id.btnShare);
            }
        }
    }
}