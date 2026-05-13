package com.app.nhatkycuaem;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.Calendar;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatsMain, tvWelcome, tvQuote, tvEmotionTree, tvEmotionTreeDesc;
    private ProgressBar progressTreeHealth;
    private AppDatabase db;
    private String currentUsername;
    private EmotionTree emotionTree;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Khôi phục phiên đăng nhập
        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null) {
            currentUsername = prefs.getString("USERNAME", null);
        }

        if (currentUsername == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        // 2. Ánh xạ các View từ XML
        tvWelcome = findViewById(R.id.tvWelcome);
        tvQuote = findViewById(R.id.tvQuote);
        tvStatsMain = findViewById(R.id.tvStatsMain);
        tvEmotionTree = findViewById(R.id.tvEmotionTree);
        tvEmotionTreeDesc = findViewById(R.id.tvEmotionTreeDesc);
        progressTreeHealth = findViewById(R.id.progressTreeHealth);
        
        MaterialCardView cardEmotionTree = findViewById(R.id.cardEmotionTree);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        MaterialButton btnBlackHole = findViewById(R.id.btnBlackHole);
        MaterialButton btnGoals = findViewById(R.id.btnGoals);
        MaterialButton btnHealingStation = findViewById(R.id.btnHealingStation);
        MaterialButton btnHealingRoom = findViewById(R.id.btnHealingRoom);
        MaterialButton btnGalaxy = findViewById(R.id.btnGalaxy);
        MaterialButton btnInsightRoom = findViewById(R.id.btnInsightRoom);
        
        // 3. Thiết lập văn bản tiếng Việt
        tvWelcome.setText(String.format("Chào %s! 👋", currentUsername));

        // 4. Các sự kiện Click
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DiaryCoverActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            startActivity(intent);
        });

        btnBlackHole.setOnClickListener(v -> startActivity(new Intent(this, BlackHoleActivity.class)));
        
        btnGoals.setOnClickListener(v -> {
            Intent intent = new Intent(this, GoalsActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            startActivity(intent);
        });

        btnHealingStation.setOnClickListener(v -> {
            Intent intent = new Intent(this, HealingStationActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            startActivity(intent);
        });

        btnHealingRoom.setOnClickListener(v -> startActivity(new Intent(this, HealingRoomActivity.class)));
        
        btnGalaxy.setOnClickListener(v -> {
            Intent intent = new Intent(this, GalaxyActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            startActivity(intent);
        });
        
        btnInsightRoom.setOnClickListener(v -> {
            Intent intent = new Intent(this, InsightRoomActivity.class);
            intent.putExtra("USERNAME", currentUsername);
            startActivity(intent);
        });
        
        btnLogout.setOnClickListener(v -> logout());
        
        cardEmotionTree.setOnClickListener(v -> showEmotionTreeInfo());

        loadEmotionTree();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWeeklyStats();
    }

    private void loadWeeklyStats() {
        Calendar cal = Calendar.getInstance();
        long now = cal.getTimeInMillis();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        long weekAgo = cal.getTimeInMillis();

        Executors.newSingleThreadExecutor().execute(() -> {
            float avgMood = db.diaryDao().getAverageMood(currentUsername, weekAgo, now);
            runOnUiThread(() -> {
                updateEmotionTreeFromMood(avgMood);
                tvStatsMain.setText(avgMood > 0 ? String.format("%.1f", avgMood) : "0.0");
            });
        });
    }

    private void loadEmotionTree() {
        db.emotionTreeDao().getEmotionTree(currentUsername).observe(this, tree -> {
            if (tree == null) {
                EmotionTree newTree = new EmotionTree(currentUsername);
                Executors.newSingleThreadExecutor().execute(() -> db.emotionTreeDao().insert(newTree));
            } else {
                emotionTree = tree;
                updateEmotionTreeUI();
            }
        });
    }
    
    private void updateEmotionTreeUI() {
        if (emotionTree != null) {
            tvEmotionTree.setText(emotionTree.getTreeEmoji());
            tvEmotionTreeDesc.setText(emotionTree.getTreeDescription());
            progressTreeHealth.setProgress(emotionTree.getHealthLevel());
        }
    }
    
    private void showEmotionTreeInfo() {
        if (emotionTree != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Cây Cảm Xúc")
                    .setMessage(emotionTree.getTreeDescription() + "\n\n" +
                            "❤️ Mức độ khỏe mạnh: " + emotionTree.getHealthLevel() + "%\n" +
                            "💡 Hãy viết nhật ký mỗi ngày để cây phát triển!")
                    .setPositiveButton("Đã hiểu", null)
                    .show();
        }
    }
    
    private void updateEmotionTreeFromMood(float mood) {
        if (emotionTree != null) {
            emotionTree.updateFromMood(mood);
            Executors.newSingleThreadExecutor().execute(() -> {
                db.emotionTreeDao().update(emotionTree);
                runOnUiThread(this::updateEmotionTreeUI);
            });
        }
    }

    private void logout() {
        getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
