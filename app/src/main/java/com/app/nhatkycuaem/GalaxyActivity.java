package com.app.nhatkycuaem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import java.util.List;
import java.util.concurrent.Executors;

import java.util.Random;

public class GalaxyActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 2;
    
    private FrameLayout galaxyContainer;
    private Random random = new Random();
    private AppDatabase db;
    private String currentUsername;
    private int currentStarIndex;
    private Uri selectedImageUri;
    private List<MemoryStar> memoryStars;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_galaxy);

        galaxyContainer = findViewById(R.id.galaxyContainer);

        // Xử lý nút quay lại trên Toolbar
        findViewById(R.id.toolbarGalaxy).setOnClickListener(v -> finish());
        
        // Thêm nút quản lý ký ức
        findViewById(R.id.toolbarGalaxy).setOnLongClickListener(v -> {
            showManageMemoriesDialog();
            return true;
        });
        
        // Load dữ liệu ký ức
        currentUsername = getIntent().getStringExtra("USERNAME");
        db = AppDatabase.getInstance(this);
        loadMemoryStars();
        
        // Đợi layout ổn định rồi mới thêm sao để lấy đúng kích thước màn hình
        galaxyContainer.post(new Runnable() {
            @Override
            public void run() {
                generateStars(20); // Tạo 20 ngôi sao ngẫu nhiên
            }
        });
    }

    private void generateStars(int count) {
        int containerWidth = galaxyContainer.getWidth();
        int containerHeight = galaxyContainer.getHeight();

        for (int i = 0; i < count; i++) {
            ImageView star = new ImageView(this);

            // Sử dụng icon sao hệ thống
            star.setImageResource(android.R.drawable.btn_star_big_on);

            // Kích thước ngẫu nhiên từ 30px đến 70px
            int size = 30 + random.nextInt(40);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);

            // Vị trí ngẫu nhiên không vượt quá biên
            params.leftMargin = random.nextInt(containerWidth - size);
            params.topMargin = random.nextInt(containerHeight - size);

            star.setLayoutParams(params);

            // Độ mờ ngẫu nhiên để tạo cảm giác xa gần
            star.setAlpha(0.4f + random.nextFloat() * 0.6f);

            // Sự kiện khi chạm vào từng ngôi sao
            int starIndex = i + 1;
            star.setOnClickListener(v -> {
                currentStarIndex = starIndex;
                showMemoryDialog(starIndex);
            });
            
            // Sự kiện khi giữ vào ngôi sao để thêm/thay đổi ảnh
            star.setOnLongClickListener(v -> {
                currentStarIndex = starIndex;
                checkPermissionAndOpenGallery();
                return true;
            });

            galaxyContainer.addView(star);
        }
    }

    private void loadMemoryStars() {
        db.memoryStarDao().getAllMemoryStars(currentUsername).observe(this, new Observer<List<MemoryStar>>() {
            @Override
            public void onChanged(List<MemoryStar> stars) {
                memoryStars = stars;
                // Update star appearance based on saved memories
                updateStarAppearance();
            }
        });
    }
    
    private void updateStarAppearance() {
        // Implementation to update star appearance based on saved memories
        // This would be called after stars are generated
    }
    
    private void showManageMemoriesDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_manage_memories, null);
        
        new AlertDialog.Builder(this)
                .setTitle("Quản lý Ký Ức Thiên Hà")
                .setMessage("Chạm và giữ vào ngôi sao để thêm/thay đổi ảnh ký ức")
                .setPositiveButton("OK", null)
                .setNegativeButton("Xóa tất cả", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        db.memoryStarDao().deleteAllMemoryStars(currentUsername);
                    });
                    Toast.makeText(this, "Đã xóa tất cả ký ức", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void checkPermissionAndOpenGallery() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) 
                == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) 
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            ActivityCompat.requestPermissions(this, 
                new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE, 
                             android.Manifest.permission.READ_MEDIA_IMAGES}, 
                PERMISSION_REQUEST_CODE);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Cần quyền truy cập ảnh để chọn ký ức", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            saveMemoryForStar();
        }
    }
    
    private void saveMemoryForStar() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_memory, null);
        EditText etDescription = dialogView.findViewById(R.id.etMemoryDescription);
        
        new AlertDialog.Builder(this)
                .setTitle("Thêm Ký Ức cho Sao " + currentStarIndex)
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String description = etDescription.getText().toString().trim();
                    if (description.isEmpty()) {
                        description = "Ký ức số " + currentStarIndex;
                    }
                    
                    // Save to database
                    MemoryStar memoryStar = new MemoryStar(
                        currentUsername, 
                        currentStarIndex, 
                        selectedImageUri.toString(), 
                        description
                    );
                    
                    Executors.newSingleThreadExecutor().execute(() -> {
                        db.memoryStarDao().insert(memoryStar);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Đã lưu ký ức cho sao " + currentStarIndex, Toast.LENGTH_SHORT).show();
                            updateStarAppearance();
                        });
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    private void showMemoryDialog(int starIndex) {
        // Check if memory exists for this star
        Executors.newSingleThreadExecutor().execute(() -> {
            MemoryStar memoryStar = db.memoryStarDao().getMemoryStar(currentUsername, starIndex);
            
            runOnUiThread(() -> {
                if (memoryStar != null) {
                    // Show saved memory
                    showSavedMemoryDialog(memoryStar);
                } else {
                    // Show empty state
                    showEmptyMemoryDialog(starIndex);
                }
            });
        });
    }
    
    private void showSavedMemoryDialog(MemoryStar memoryStar) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_memory_image, null);
        ImageView ivMemory = dialogView.findViewById(R.id.ivMemory);
        TextView tvMemoryDesc = dialogView.findViewById(R.id.tvMemoryDesc);
        Toolbar toolbar = dialogView.findViewById(R.id.toolbarMemory);
        
        // Hiển thị ảnh đã lưu
        ivMemory.setImageURI(Uri.parse(memoryStar.getImagePath()));
        tvMemoryDesc.setText(memoryStar.getDescription());
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        dialog.show();
        
        // Xử lý nút đóng
        toolbar.setNavigationOnClickListener(v -> dialog.dismiss());
    }
    
    private void showEmptyMemoryDialog(int starIndex) {
        new AlertDialog.Builder(this)
                .setTitle("Sao " + starIndex)
                .setMessage("Chưa có ký ức nào được lưu.\n\nGiữ vào ngôi sao để thêm ảnh ký ức.")
                .setPositiveButton("OK", null)
                .show();
    }
}