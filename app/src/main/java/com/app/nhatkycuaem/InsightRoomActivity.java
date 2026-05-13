package com.app.nhatkycuaem;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

public class InsightRoomActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insight_room);

        MaterialToolbar toolbar = findViewById(R.id.toolbarInsight);
        toolbar.setNavigationOnClickListener(v -> finish());

        MaterialCardView cardBigFive = findViewById(R.id.cardBigFive);
        MaterialCardView cardOverthinking = findViewById(R.id.cardOverthinking);
        MaterialCardView cardBurnout = findViewById(R.id.cardBurnout);

        cardBigFive.setOnClickListener(v -> {
            startActivity(new Intent(this, BigFiveTestActivity.class));
        });

        cardOverthinking.setOnClickListener(v -> {
            Intent intent = new Intent(this, PsychologicalQuizActivity.class);
            intent.putExtra("QUIZ_TYPE", "OVERTHINKING");
            startActivity(intent);
        });

        cardBurnout.setOnClickListener(v -> {
            Intent intent = new Intent(this, PsychologicalQuizActivity.class);
            intent.putExtra("QUIZ_TYPE", "BURNOUT");
            startActivity(intent);
        });
    }
}
