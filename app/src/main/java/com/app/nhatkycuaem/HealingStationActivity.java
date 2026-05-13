package com.app.nhatkycuaem;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class HealingStationActivity extends AppCompatActivity {

    private ImageView ivTeddyBear;
    private TextView tvNegativeScore, tvMotivationText;
    private int negativeScore = 100; // Bắt đầu với 100 điểm tiêu cực
    private int punchCount = 0; // Đếm số lần đấm
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_healing_station);

        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbarHealingStation);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivTeddyBear = findViewById(R.id.ivTeddyBear);
        tvNegativeScore = findViewById(R.id.tvNegativeScore);
        tvMotivationText = findViewById(R.id.tvMotivationText);

        updateUI();

        // Thêm sự kiện click vào gấu bông
        ivTeddyBear.setOnClickListener(v -> punchTeddyBear());
    }

    private void punchTeddyBear() {
        // Giảm điểm tiêu cực và tăng số lần đấm
        negativeScore = Math.max(0, negativeScore - 1);
        punchCount++;
        
        // Animation đấm vào gấu
        animatePunch();
        
        // Update UI
        updateUI();
        
        // Hiệu ứng rung nhẹ
        ivTeddyBear.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() -> {
                    ivTeddyBear.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(200)
                            .setInterpolator(new BounceInterpolator())
                            .start();
                })
                .start();
    }

    private void animatePunch() {
        // Animation gấu bị đấm
        ObjectAnimator rotation = ObjectAnimator.ofFloat(ivTeddyBear, "rotation", 0f, 15f, -15f, 0f);
        rotation.setDuration(300);
        rotation.setInterpolator(new AccelerateDecelerateInterpolator());
        rotation.start();

        // Animation di chuyển nhẹ
        ivTeddyBear.animate()
                .translationX(20f)
                .setDuration(150)
                .withEndAction(() -> {
                    ivTeddyBear.animate()
                            .translationX(0f)
                            .setDuration(150)
                            .start();
                })
                .start();
    }

    private void updateUI() {
        tvNegativeScore.setText("Cảm xúc tiêu cực: " + negativeScore);
        
        // Cập nhật text động lực dựa trên điểm tiêu cực
        if (negativeScore <= 0) {
            tvMotivationText.setText("🎉 Tuyệt vời! Bạn đã giải tỏa hết cảm xúc tiêu cực!");
        } else if (negativeScore <= 20) {
            tvMotivationText.setText("💪 Sắp rồi! Cố gắng thêm chút nữa!");
        } else if (negativeScore <= 50) {
            tvMotivationText.setText("👍 Tốt lắm! Tiếp tục đấm vào gấu bông!");
        } else {
            tvMotivationText.setText("😤 Đấm mạnh vào gấu bông để giải tỏa cảm xúc!");
        }
        
        // Hiệu ứng gấu cũ đi dựa trên số lần đấm
        updateTeddyBearCondition();
    }
    
    private void updateTeddyBearCondition() {
        // Xóa color filter cũ
        ivTeddyBear.clearColorFilter();
        
        // Tính toán độ cũ dựa trên số lần đấm (0-100 lần)
        float wearLevel = Math.min(punchCount / 100f, 1.0f);
        
        // Alpha: gấu càng cũ càng mờ (nhưng không quá mờ)
        float alpha = Math.max(0.7f, 1.0f - (wearLevel * 0.3f));
        ivTeddyBear.setAlpha(alpha);
        
        // Rotation: gấu hơi nghiêng do bị đấm nhiều
        float rotation = wearLevel * 15f; // Nghiêng tối đa 15 độ
        ivTeddyBear.setRotation(rotation);
        
        // Scale: gấu hơi bị "móp" do bị đấm nhiều
        float scaleX = Math.max(0.8f, 1.0f - (wearLevel * 0.2f));
        float scaleY = Math.max(0.9f, 1.0f - (wearLevel * 0.1f));
        ivTeddyBear.setScaleX(scaleX);
        ivTeddyBear.setScaleY(scaleY);
        
        // Cập nhật text mô tả trạng thái gấu
        String bearCondition = "";
        if (wearLevel < 0.1f) {
            bearCondition = "🐻 Gấu bông còn mới tinh!";
        } else if (wearLevel < 0.3f) {
            bearCondition = "🐻‍❄️️ Gấu bông bắt đầu có dấu hiệu...";
        } else if (wearLevel < 0.5f) {
            bearCondition = "🐻‍⬛️ Gấu bông hơi cũ một chút";
        } else if (wearLevel < 0.7f) {
            bearCondition = "🐻‍🔥 Gấu bông đã khá cũ";
        } else {
            bearCondition = "🐻‍⚰️️ Gấu bông đã hỏng hoàn toàn!";
        }
        tvMotivationText.setText(tvMotivationText.getText() + "\n" + bearCondition);
    }
}
