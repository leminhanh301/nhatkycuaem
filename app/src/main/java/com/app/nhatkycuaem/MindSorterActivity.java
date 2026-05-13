package com.app.nhatkycuaem;

import android.content.ClipData;
import android.content.ClipDescription;
import android.graphics.Color;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class MindSorterActivity extends AppCompatActivity {

    private EditText etThought;
    private MaterialButton btnAddThought;
    private FrameLayout containerThoughts;
    private MaterialCardView circleInner, circleOuter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mind_sorter);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSorter);
        toolbar.setNavigationOnClickListener(v -> finish());

        etThought = findViewById(R.id.etThought);
        btnAddThought = findViewById(R.id.btnAddThought);
        containerThoughts = findViewById(R.id.containerThoughts);
        circleInner = findViewById(R.id.circleInner);
        circleOuter = findViewById(R.id.circleOuter);

        btnAddThought.setOnClickListener(v -> createThoughtCard());

        setupDragListeners();
    }

    private void createThoughtCard() {
        String thought = etThought.getText().toString().trim();
        if (thought.isEmpty()) return;

        MaterialCardView card = new MaterialCardView(this);
        card.setRadius(40);
        card.setCardElevation(8);
        card.setTag("thought_card"); // Sửa lỗi: Thêm tag để nhận diện khi kéo

        TextView tv = new TextView(this);
        tv.setText(thought);
        tv.setPadding(32, 16, 32, 16);
        tv.setTextColor(Color.BLACK);
        card.addView(tv);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        // Đặt ở vị trí ngẫu nhiên để không bị đè lên nhau
        params.leftMargin = 100 + (int)(Math.random() * 300);
        params.topMargin = 50 + (int)(Math.random() * 200);
        card.setLayoutParams(params);

        card.setOnLongClickListener(v -> {
            ClipData.Item item = new ClipData.Item((CharSequence) v.getTag());
            ClipData dragData = new ClipData(
                    (CharSequence) v.getTag(),
                    new String[]{ClipDescription.MIMETYPE_TEXT_PLAIN},
                    item);
            View.DragShadowBuilder myShadow = new View.DragShadowBuilder(card);
            v.startDragAndDrop(dragData, myShadow, v, 0);
            v.setVisibility(View.INVISIBLE); // Ẩn khi đang kéo
            return true;
        });

        containerThoughts.addView(card);
        etThought.setText("");
    }

    private void setupDragListeners() {
        View.OnDragListener dragListener = (v, event) -> {
            View view = (View) event.getLocalState();
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;
                case DragEvent.ACTION_DROP:
                    if (v.getId() == R.id.circleOuter) {
                        // HIỆU ỨNG ĐẶC SẮC: Tan biến vào hư không
                        view.animate().alpha(0f).scaleX(0f).scaleY(0f).setDuration(800).withEndAction(() -> {
                            containerThoughts.removeView(view);
                            Toast.makeText(this, "Đã buông bỏ thành công ✨", Toast.LENGTH_SHORT).show();
                        }).start();
                    } else if (v.getId() == R.id.circleInner) {
                        // HIỆU ỨNG ĐẶC SẮC: Tỏa sáng vì nằm trong tầm tay
                        view.setVisibility(View.VISIBLE);
                        view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(300).withEndAction(() -> {
                            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
                        }).start();
                        ((MaterialCardView)view).setStrokeColor(Color.parseColor("#4CAF50"));
                        ((MaterialCardView)view).setStrokeWidth(4);
                        Toast.makeText(this, "Hãy hành động ngay thôi! 💪", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    if (!event.getResult()) {
                        view.setVisibility(View.VISIBLE); // Hiện lại nếu kéo trượt
                    }
                    return true;
            }
            return false;
        };

        circleInner.setOnDragListener(dragListener);
        circleOuter.setOnDragListener(dragListener);
    }
}
