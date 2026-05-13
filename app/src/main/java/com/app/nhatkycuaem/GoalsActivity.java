package com.app.nhatkycuaem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;
import java.util.concurrent.Executors;

public class GoalsActivity extends AppCompatActivity implements GoalAdapter.OnGoalClickListener {

    private RecyclerView rvGoals;
    private GoalAdapter adapter;
    private ExtendedFloatingActionButton fabAddGoal;
    private AppDatabase db;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);

        currentUsername = getIntent().getStringExtra("USERNAME");
        if (currentUsername == null) {
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);
        rvGoals = findViewById(R.id.rvGoals);
        fabAddGoal = findViewById(R.id.fabAddGoal);

        adapter = new GoalAdapter(this);
        rvGoals.setLayoutManager(new LinearLayoutManager(this));
        rvGoals.setAdapter(adapter);

        fabAddGoal.setOnClickListener(v -> showAddGoalDialog());

        // Xử lý nút quay lại trên Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        observeGoals();
    }

    private void observeGoals() {
        db.goalDao().getGoals(currentUsername).observe(this, goals -> {
            if (goals != null) {
                adapter.setGoals(goals);
            }
        });
    }

    private void showAddGoalDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_goal, null);
        EditText etGoalTitle = view.findViewById(R.id.etGoalTitle);

        new AlertDialog.Builder(this)
                .setTitle("Thêm mục tiêu mới")
                .setView(view)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String title = etGoalTitle.getText().toString().trim();
                    if (!title.isEmpty()) {
                        saveGoal(title);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void saveGoal(String title) {
        Goal goal = new Goal(currentUsername, title, false);
        Executors.newSingleThreadExecutor().execute(() -> {
            db.goalDao().insert(goal);
        });
    }

    @Override
    public void onGoalCheckChanged(Goal goal) {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.goalDao().update(goal);
        });
    }
    
    @Override
    public void onGoalClick(Goal goal) {
        showGoalStepsDialog(goal);
    }
    
    private void showGoalStepsDialog(Goal goal) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_goal_steps, null);
        LinearLayout stepsContainer = view.findViewById(R.id.stepsContainer);
        TextView tvGoalTitle = view.findViewById(R.id.tvGoalTitle);
        EditText etNewStep = view.findViewById(R.id.etNewStep);
        
        tvGoalTitle.setText(goal.getTitle());
        
        // Load các bước con hiện có
        db.goalStepsDao().getStepsForGoal(goal.getId()).observe(this, new Observer<List<GoalSteps>>() {
            @Override
            public void onChanged(List<GoalSteps> steps) {
                displaySteps(stepsContainer, steps, goal);
            }
        });
        
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Các bước hoàn thành mục tiêu")
                .setView(view)
                .setPositiveButton("Đóng", null)
                .setNegativeButton("Thêm bước", (d, which) -> {
                    String stepDesc = etNewStep.getText().toString().trim();
                    if (!stepDesc.isEmpty()) {
                        addNewStep(goal.getId(), stepDesc);
                    }
                })
                .show();
        
        // Cho phép thêm nhiều bước
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v -> {
            String stepDesc = etNewStep.getText().toString().trim();
            if (!stepDesc.isEmpty()) {
                addNewStep(goal.getId(), stepDesc);
                etNewStep.setText("");
            }
        });
    }
    
    private void displaySteps(LinearLayout container, List<GoalSteps> steps, Goal goal) {
        container.removeAllViews();
        
        for (GoalSteps step : steps) {
            View stepView = LayoutInflater.from(this).inflate(R.layout.item_goal_step, null);
            CheckBox cbStep = stepView.findViewById(R.id.cbStep);
            TextView tvStepDesc = stepView.findViewById(R.id.tvStepDesc);
            
            cbStep.setChecked(step.isCompleted());
            tvStepDesc.setText(step.getStepDescription());
            
            cbStep.setOnCheckedChangeListener((buttonView, isChecked) -> {
                updateStepStatus(step, isChecked, goal);
            });
            
            container.addView(stepView);
        }
    }
    
    private void addNewStep(int goalId, String stepDescription) {
        GoalSteps newStep = new GoalSteps(goalId, currentUsername, stepDescription);
        Executors.newSingleThreadExecutor().execute(() -> {
            db.goalStepsDao().insert(newStep);
        });
    }
    
    private void updateStepStatus(GoalSteps step, boolean isCompleted, Goal goal) {
        step.setCompleted(isCompleted);
        Executors.newSingleThreadExecutor().execute(() -> {
            db.goalStepsDao().update(step);
            
            // Kiểm tra xem tất cả các bước đã hoàn thành chưa
            int completedCount = db.goalStepsDao().getCompletedStepsCount(goal.getId());
            int totalCount = db.goalStepsDao().getTotalStepsCount(goal.getId());
            
            if (completedCount == totalCount && totalCount > 0) {
                // Tự động hoàn thành mục tiêu lớn
                goal.setCompleted(true);
                db.goalDao().update(goal);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "🎉 Chúc mừng! Bạn đã hoàn thành mục tiêu: " + goal.getTitle(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
