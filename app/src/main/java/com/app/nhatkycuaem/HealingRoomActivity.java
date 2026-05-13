package com.app.nhatkycuaem;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class HealingRoomActivity extends AppCompatActivity {

    private MaterialCardView cvBreathingCircle;
    private TextView tvBreathText;
    private MaterialButton btnRainSound, btnForestSound;
    private MediaPlayer mediaPlayer;
    private List<String> healingTracks;
    private int currentTrackIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_healing_room);

        MaterialToolbar toolbar = findViewById(R.id.toolbarHealing);
        toolbar.setNavigationOnClickListener(v -> finish());

        cvBreathingCircle = findViewById(R.id.cvBreathingCircle);
        tvBreathText = findViewById(R.id.tvBreathText);
        btnRainSound = findViewById(R.id.btnRainSound);
        btnForestSound = findViewById(R.id.btnForestSound);

        // Khởi tạo danh sách nhạc chữa lành
        healingTracks = new ArrayList<>();
        healingTracks.add("rain_sound"); // Tiếng mưa thư giãn
        healingTracks.add("forest_sound"); // Tiếng rừng bình yên
        healingTracks.add("ocean_sound"); // Tiếng sóng biển
        healingTracks.add("piano_sound"); // Nhạc piano dịu dàng

        btnRainSound.setOnClickListener(v -> playHealingSound(0));
        btnForestSound.setOnClickListener(v -> playHealingSound(1));

        startBreathingAnimation();
    }

    private void startBreathingAnimation() {
        ScaleAnimation breathe = new ScaleAnimation(
                1f, 1.3f, 1f, 1.3f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        breathe.setDuration(4000);
        breathe.setRepeatCount(Animation.INFINITE);
        breathe.setRepeatMode(Animation.REVERSE);
        breathe.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationEnd(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {
                if (tvBreathText.getText().toString().equals("Hít vào")) {
                    tvBreathText.setText("Thở ra");
                } else {
                    tvBreathText.setText("Hít vào");
                }
            }
        });
        cvBreathingCircle.startAnimation(breathe);
    }

    private void playHealingSound(int trackIndex) {
        // Dừng nhạc hiện tại nếu có
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        currentTrackIndex = trackIndex;
        String trackName = healingTracks.get(trackIndex);

        try {
            int resourceId = getResources().getIdentifier(
                trackName, "raw", getPackageName());

            if (resourceId == 0) {
                Toast.makeText(this, "Không tìm thấy file âm thanh: " + trackName, Toast.LENGTH_LONG).show();
                return;
            }

            mediaPlayer = MediaPlayer.create(this, resourceId);
            mediaPlayer.start();

            Toast.makeText(this, "Đang phát: " + getTrackDisplayName(trackName) + " ", Toast.LENGTH_SHORT).show();

            // Tự động dừng khi nhạc hết
            mediaPlayer.setOnCompletionListener(mp -> {
                mediaPlayer.release();
                mediaPlayer = null;
            });

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi phát nhạc: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String getTrackDisplayName(String trackName) {
        switch (trackName) {
            case "rain": return "Tiếng mưa thư giãn";
            case "forest": return "Tiếng rừng bình yên";
            case "ocean": return "Tiếng sóng biển";
            case "piano": return "Nhạc piano dịu dàng";
            default: return trackName;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
