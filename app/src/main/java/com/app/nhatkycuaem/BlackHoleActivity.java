package com.app.nhatkycuaem;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.view.animation.ScaleAnimation;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class BlackHoleActivity extends AppCompatActivity {

    private EditText etNegativeThought;
    private MaterialButton btnVanish;
    private View vHoleEffect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_black_hole);

        etNegativeThought = findViewById(R.id.etNegativeThought);
        btnVanish = findViewById(R.id.btnVanish);
        vHoleEffect = findViewById(R.id.vHoleEffect);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Kích hoạt vòng xoáy ngay khi vào
        vHoleEffect.setVisibility(View.VISIBLE);
        startVortexAnimation();

        btnVanish.setOnClickListener(v -> vanishThought());
    }

    private void startVortexAnimation() {
        // Hiệu ứng xoay liên tục
        RotateAnimation rotate = new RotateAnimation(0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(4000);
        rotate.setRepeatCount(Animation.INFINITE);
        rotate.setInterpolator(new LinearInterpolator());
        
        // Hiệu ứng đập nhẹ (như nhịp tim của vũ trụ)
        ScaleAnimation pulse = new ScaleAnimation(1f, 1.1f, 1f, 1.1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(2000);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);

        vHoleEffect.startAnimation(rotate);
        // Có thể kết hợp cả 2 nhưng Animation thường ghi đè, dùng AnimationSet nếu cần.
        // Ở đây ưu tiên xoay để sống động.
    }

    private void vanishThought() {
        String thought = etNegativeThought.getText().toString().trim();
        if (thought.isEmpty()) {
            Toast.makeText(this, "Hãy trút bỏ nỗi lòng trước đã...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tăng tốc vòng xoáy khi đang hút
        vHoleEffect.animate().scaleX(1.5f).scaleY(1.5f).setDuration(500).withEndAction(() -> {
            vHoleEffect.animate().scaleX(1.0f).scaleY(1.0f).setDuration(1000).start();
        }).start();

        // Hiệu ứng chữ bị hút vào tâm
        Animation scaleDown = new ScaleAnimation(1f, 0f, 1f, 0f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scaleDown.setDuration(1500);
        
        etNegativeThought.startAnimation(scaleDown);
        
        scaleDown.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {}
            @Override public void onAnimationEnd(Animation animation) {
                etNegativeThought.setText("");
                etNegativeThought.setScaleX(1f);
                etNegativeThought.setScaleY(1f);
                Toast.makeText(BlackHoleActivity.this, "Đã tan biến vào hư không. Hãy mỉm cười nhé! ✨", Toast.LENGTH_LONG).show();
            }
        });
    }
}
