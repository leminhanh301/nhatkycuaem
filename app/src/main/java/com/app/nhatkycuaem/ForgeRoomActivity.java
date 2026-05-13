package com.app.nhatkycuaem;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

public class ForgeRoomActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forge_room);

        MaterialToolbar toolbar = findViewById(R.id.toolbarForge);
        toolbar.setNavigationOnClickListener(v -> finish());

        MaterialCardView cardMindSorter = findViewById(R.id.cardMindSorter);
        MaterialCardView cardEmotionWheel = findViewById(R.id.cardEmotionWheel);
        MaterialCardView cardPerspectiveFilter = findViewById(R.id.cardPerspectiveFilter);
        MaterialCardView cardFailureData = findViewById(R.id.cardFailureData);

        cardMindSorter.setOnClickListener(v -> startActivity(new Intent(this, MindSorterActivity.class)));
        cardEmotionWheel.setOnClickListener(v -> startActivity(new Intent(this, EmotionWheelActivity.class)));
        cardPerspectiveFilter.setOnClickListener(v -> startActivity(new Intent(this, PerspectiveFilterActivity.class)));
        cardFailureData.setOnClickListener(v -> startActivity(new Intent(this, FailureRecordsActivity.class)));
    }
}
