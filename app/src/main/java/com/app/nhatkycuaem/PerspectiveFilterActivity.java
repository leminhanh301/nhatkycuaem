package com.app.nhatkycuaem;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class PerspectiveFilterActivity extends AppCompatActivity {

    private EditText etNegative, etEvidence, etAdvice;
    private MaterialButton btnFilterAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perspective_filter);

        MaterialToolbar toolbar = findViewById(R.id.toolbarFilter);
        toolbar.setNavigationOnClickListener(v -> finish());

        etNegative = findViewById(R.id.etNegative);
        etEvidence = findViewById(R.id.etEvidence);
        etAdvice = findViewById(R.id.etAdvice);
        btnFilterAction = findViewById(R.id.btnFilterAction);

        btnFilterAction.setOnClickListener(v -> processPerspective());
    }

    private void processPerspective() {
        String negative = etNegative.getText().toString().trim();
        String evidence = etEvidence.getText().toString().trim();
        String advice = etAdvice.getText().toString().trim();

        if (negative.isEmpty() || evidence.isEmpty() || advice.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ các bước rèn luyện", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Tư Duy Mới Đã Hình Thành")
                .setMessage("Bạn đã đối diện với suy nghĩ: \"" + negative + "\"\n\nBằng chứng thực tế cho thấy điều đó không hoàn toàn đúng. Hãy giữ vững lời khuyên: \"" + advice + "\"")
                .setPositiveButton("Ghi nhớ và Thoát", (dialog, which) -> finish())
                .show();
    }
}
