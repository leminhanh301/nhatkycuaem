package com.app.nhatkycuaem;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.concurrent.Executors;

public class AddEntryActivity extends AppCompatActivity {

    private TextInputEditText etContent;
    private RatingBar rbMood;
    private SwitchMaterial swSnacks;
    private MaterialButton btnSave, btnPickImage;
    private ImageView ivSelectedImage;
    private MaterialCardView cardImage;
    private RecyclerView rvRecentEntries;
    private DiaryAdapter recentEntriesAdapter;
    private String currentImagePath = null;
    private AppDatabase db;
    private String currentUsername;

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    ivSelectedImage.setImageURI(uri);
                    cardImage.setVisibility(View.VISIBLE);
                    currentImagePath = uri.toString();
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        // Bỏ qua nếu không thể lấy quyền truy cập lâu dài
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_entry);

        // Khôi phục Username an toàn
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null) {
            SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            currentUsername = prefs.getString("USERNAME", null);
        }

        if (currentUsername == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        // Ánh xạ View
        etContent = findViewById(R.id.etContent);
        rbMood = findViewById(R.id.rbMood);
        swSnacks = findViewById(R.id.swSnacks);
        btnSave = findViewById(R.id.btnSave);
        btnPickImage = findViewById(R.id.btnPickImage);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        cardImage = findViewById(R.id.cardImage);
        rvRecentEntries = findViewById(R.id.rvRecentEntries);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        // Setup RecyclerView cho nhật ký gần đây
        recentEntriesAdapter = new DiaryAdapter();
        rvRecentEntries.setLayoutManager(new LinearLayoutManager(this));
        rvRecentEntries.setAdapter(recentEntriesAdapter);

        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnSave.setOnClickListener(v -> saveEntry());
        
        // Load danh sách nhật ký gần đây
        loadRecentEntries();
    }

    private void saveEntry() {
        String content = etContent.getText().toString().trim();
        int mood = (int) rbMood.getRating();
        boolean snacks = swSnacks.isChecked();

        if (content.isEmpty()) {
            Toast.makeText(this, "Hãy để lại vài dòng tâm sự nhé!", Toast.LENGTH_SHORT).show();
            return;
        }

        DiaryEntry entry = new DiaryEntry(
                currentUsername,
                System.currentTimeMillis(),
                content,
                currentImagePath,
                mood,
                0,
                0f,
                snacks,
                5
        );

        Executors.newSingleThreadExecutor().execute(() -> {
            db.diaryDao().insert(entry);
            runOnUiThread(() -> {
                Toast.makeText(this, "Kỷ niệm đã được lưu giữ ✨", Toast.LENGTH_SHORT).show();
                // Không đóng activity, chỉ load lại danh sách
                loadRecentEntries();
                // Xóa nội dung form để chuẩn bị cho entry mới
                etContent.setText("");
                rbMood.setRating(3);
                swSnacks.setChecked(false);
                if (currentImagePath != null) {
                    currentImagePath = null;
                    ivSelectedImage.setImageURI(null);
                    cardImage.setVisibility(View.GONE);
                }
            });
        });
    }
    
    private void loadRecentEntries() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<DiaryEntry> entries = db.diaryDao().getAllEntriesSync(currentUsername);
            runOnUiThread(() -> {
                // Lấy 5 entry gần nhất
                if (entries.size() > 0) {
                    List<DiaryEntry> recentEntries = entries.subList(0, Math.min(5, entries.size()));
                    recentEntriesAdapter.setEntries(recentEntries);
                }
            });
        });
    }
}
