package com.app.nhatkycuaem;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class DiaryCoverActivity extends AppCompatActivity {

    private String currentUsername;
    private MaterialCardView cardBookCover;
    private TextView tvBookOwner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diary_cover);

        // Lấy Username từ Intent hoặc SharedPreferences
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null) {
            SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            currentUsername = prefs.getString("USERNAME", null);
        }

        if (currentUsername == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cardBookCover = findViewById(R.id.cardBookCover);
        tvBookOwner = findViewById(R.id.tvBookOwner);
        tvBookOwner.setText("Nhật ký của " + currentUsername);

        // Thay đổi: Khi bấm vào bìa sách sẽ hiện hộp thoại mật khẩu
        cardBookCover.setOnClickListener(v -> showPasswordDialog());
    }

    private void showPasswordDialog() {
        View viewInflated = LayoutInflater.from(this).inflate(R.layout.dialog_password, null);
        final EditText input = viewInflated.findViewById(R.id.etPasswordConfirm);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(viewInflated)
                .setCancelable(true)
                .create();

        // Làm cho nền trong suốt để hiển thị bo góc của custom background
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "MỞ KHÓA", (d, which) -> {
            // Sẽ ghi đè ở dưới để tránh đóng dialog khi nhập sai
        });
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "HỦY", (d, which) -> dialog.dismiss());

        dialog.show();

        // Ghi đè nút POSITIVE để kiểm tra mật khẩu
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String password = input.getText().toString();
            verifyPassword(password, dialog, viewInflated);
        });
    }

    private void verifyPassword(String password, AlertDialog dialog, View dialogView) {
        AppDatabase db = AppDatabase.getInstance(this);
        new Thread(() -> {
            // Kiểm tra thông tin đăng nhập (mật khẩu) trong Database
            User user = db.userDao().login(currentUsername, password);
            runOnUiThread(() -> {
                if (user != null) {
                    // MẬT KHẨU ĐÚNG: Đóng dialog và chạy hiệu ứng lật trang
                    dialog.dismiss();
                    cardBookCover.animate()
                            .rotationY(-90f)
                            .alpha(0f)
                            .setDuration(800)
                            .withEndAction(() -> {
                                Intent intent = new Intent(DiaryCoverActivity.this, AddEntryActivity.class);
                                intent.putExtra("USERNAME", currentUsername);
                                startActivity(intent);
                                finish();
                            }).start();
                } else {
                    // MẬT KHẨU SAI: Hiệu ứng rung lắc và thông báo
                    Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
                    dialogView.startAnimation(shake);
                    Toast.makeText(DiaryCoverActivity.this, "Mật mã bí mật không chính xác!", Toast.LENGTH_SHORT).show();
                    ((EditText)dialogView.findViewById(R.id.etPasswordConfirm)).setText("");
                }
            });
        }).start();
    }
}
