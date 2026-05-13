package com.app.nhatkycuaem;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class FailureRecordsActivity extends AppCompatActivity {

    private RecyclerView rvFailureRecords;
    private FailureRecordsAdapter adapter;
    private AppDatabase db;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_failure_records);

        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("USERNAME", null);

        if (currentUsername == null) {
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);
        rvFailureRecords = findViewById(R.id.rvFailureRecords);
        ExtendedFloatingActionButton fabAddFailure = findViewById(R.id.fabAddFailure);

        MaterialToolbar toolbar = findViewById(R.id.toolbarFailure);
        toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new FailureRecordsAdapter();
        rvFailureRecords.setLayoutManager(new LinearLayoutManager(this));
        rvDiaryDecor(); // Optional decor if needed
        rvFailureRecords.setAdapter(adapter);

        fabAddFailure.setOnClickListener(v -> {
            startActivity(new Intent(this, AddFailureActivity.class));
        });

        observeRecords();
    }

    private void rvDiaryDecor() {
        // Simple decor if needed
    }

    private void observeRecords() {
        db.failureRecordDao().getRecords(currentUsername).observe(this, records -> {
            if (records != null) {
                adapter.setRecords(records);
            }
        });
    }
}
