package com.app.nhatkycuaem;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.concurrent.Executors;

public class AddFailureActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDesc;
    private EditText etLesson;
    private MaterialButton btnSave;
    private AppDatabase db;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_failure);

        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", null);

        if (currentUsername == null) {
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAddFailure);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etFailureTitle);
        etDesc = findViewById(R.id.etFailureDesc);
        etLesson = findViewById(R.id.etFailureLesson);
        btnSave = findViewById(R.id.btnSaveFailure);

        btnSave.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String lesson = etLesson.getText().toString().trim();

        if (title.isEmpty() || lesson.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên sự kiện và dữ liệu rút ra", Toast.LENGTH_SHORT).show();
            return;
        }

        FailureRecord record = new FailureRecord(currentUsername, title, desc, lesson, System.currentTimeMillis());

        Executors.newSingleThreadExecutor().execute(() -> {
            db.failureRecordDao().insert(record);
            runOnUiThread(() -> {
                Toast.makeText(this, "Đã lưu dữ liệu thử thách!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
