package com.app.nhatkycuaem;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmotionWheelActivity extends AppCompatActivity {

    private TextView tvEmotionPath;
    private FrameLayout wheelContainer;
    private MaterialButton btnResetEmotion, btnFinishEmotion;
    
    private String currentPath = "Tôi đang cảm thấy...";
    
    // Data structure for emotions
    private final Map<String, List<String>> layer2Map = new HashMap<>();
    private final Map<String, List<String>> layer3Map = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emotion_wheel);

        initData();

        MaterialToolbar toolbar = findViewById(R.id.toolbarEmotion);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvEmotionPath = findViewById(R.id.tvEmotionPath);
        wheelContainer = findViewById(R.id.wheelContainer);
        btnResetEmotion = findViewById(R.id.btnResetEmotion);
        btnFinishEmotion = findViewById(R.id.btnFinishEmotion);

        btnResetEmotion.setOnClickListener(v -> resetWheel());
        btnFinishEmotion.setOnClickListener(v -> {
            Toast.makeText(this, "Cảm xúc đã được xác định. Hãy bao dung với bản thân nhé!", Toast.LENGTH_LONG).show();
            finish();
        });

        showLayer(1, null);
    }

    private void initData() {
        // Layer 1 to 2
        layer2Map.put("Buồn", Arrays.asList("Thất vọng", "Cô đơn", "Có lỗi"));
        layer2Map.put("Vui", Arrays.asList("Hạnh phúc", "Tự hào", "Lạc quan"));
        layer2Map.put("Giận", Arrays.asList("Bất mãn", "Ghen tị", "Căm phẫn"));
        layer2Map.put("Sợ", Arrays.asList("Lo lắng", "Bất an", "Yếu thế"));

        // Layer 2 to 3
        layer3Map.put("Thất vọng", Arrays.asList("Bị phản bội", "Nản chí"));
        layer3Map.put("Cô đơn", Arrays.asList("Bị bỏ rơi", "Trống rỗng"));
        layer3Map.put("Có lỗi", Arrays.asList("Hối hận", "Xấu hổ"));
        layer3Map.put("Lo lắng", Arrays.asList("Áp lực", "Hoảng loạn"));
    }

    private void showLayer(int layer, String parentEmotion) {
        wheelContainer.removeAllViews();
        List<String> emotions;

        if (layer == 1) {
            emotions = new ArrayList<>(layer2Map.keySet());
        } else if (layer == 2) {
            emotions = layer2Map.get(parentEmotion);
        } else {
            emotions = layer3Map.get(parentEmotion);
        }

        if (emotions == null || emotions.isEmpty()) {
            finalizeEmotion();
            return;
        }

        for (int i = 0; i < emotions.size(); i++) {
            String emotion = emotions.get(i);
            MaterialButton btn = new MaterialButton(this);
            btn.setText(emotion);
            btn.setAllCaps(false);
            btn.setCornerRadius(100);
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#1E1E1E")));
            btn.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFD700")));
            btn.setStrokeWidth(2);
            
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.CENTER;
            
            // Simple circular positioning
            double angle = (2 * Math.PI * i) / emotions.size();
            int radius = 300;
            params.setMargins((int) (Math.cos(angle) * radius), (int) (Math.sin(angle) * radius), 0, 0);
            
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> {
                currentPath += " -> " + emotion;
                tvEmotionPath.setText(currentPath);
                btnResetEmotion.setVisibility(View.VISIBLE);
                showLayer(layer + 1, emotion);
            });
            
            wheelContainer.addView(btn);
        }
    }

    private void finalizeEmotion() {
        wheelContainer.removeAllViews();
        TextView tvResult = new TextView(this);
        tvResult.setText("Bạn đã định danh được cảm xúc của mình.\nViệc gọi tên giúp tâm trí bình tĩnh lại.");
        tvResult.setTextColor(Color.parseColor("#4CAF50"));
        tvResult.setGravity(Gravity.CENTER);
        wheelContainer.addView(tvResult);
        btnFinishEmotion.setVisibility(View.VISIBLE);
    }

    private void resetWheel() {
        currentPath = "Tôi đang cảm thấy...";
        tvEmotionPath.setText(currentPath);
        btnResetEmotion.setVisibility(View.GONE);
        btnFinishEmotion.setVisibility(View.GONE);
        showLayer(1, null);
    }
}
