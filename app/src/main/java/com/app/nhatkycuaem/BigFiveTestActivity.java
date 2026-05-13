package com.app.nhatkycuaem;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.concurrent.Executors;

public class BigFiveTestActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView tvQuestionCount, tvQuestionContent;
    private RadioGroup rgOptions;
    private MaterialButton btnNext;
    
    private int currentQuestionIndex = 0;
    private int[] scores = new int[20];
    
    private final String[] questions = {
            "Tôi là người hay lo âu, dễ bị căng thẳng.",
            "Tôi thích giao lưu, gặp gỡ nhiều người mới.",
            "Tôi là người có trí tưởng tượng phong phú.",
            "Tôi có xu hướng tin tưởng vào lòng tốt của mọi người.",
            "Tôi làm việc rất có kế hoạch và kỷ luật.",
            "Tôi thường cảm thấy buồn bã hoặc chán nản.",
            "Tôi cảm thấy tràn đầy năng lượng khi ở giữa đám đông.",
            "Tôi yêu nghệ thuật và các ý tưởng trừu tượng.",
            "Tôi dễ dàng tha thứ cho lỗi lầm của người khác.",
            "Tôi luôn hoàn thành công việc đúng thời hạn.",
            "Tôi dễ bị kích động hoặc nổi nóng.",
            "Tôi là người trầm tính và ít nói.",
            "Tôi không thích những thay đổi quá lớn.",
            "Tôi hay tranh cãi hoặc phản bác người khác.",
            "Tôi thỉnh thoảng hay cẩu thả trong công việc.",
            "Tôi giữ được bình tĩnh ngay cả trong áp lực.",
            "Tôi thích là trung tâm của sự chú ý.",
            "Tôi luôn tìm kiếm những trải nghiệm mới lạ.",
            "Tôi là người chu đáo và hay giúp đỡ mọi người.",
            "Tôi luôn chuẩn bị kỹ lưỡng cho mọi tình huống."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_big_five_test);

        MaterialToolbar toolbar = findViewById(R.id.toolbarBigFive);
        toolbar.setNavigationOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressBarTest);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvQuestionContent = findViewById(R.id.tvQuestionContent);
        rgOptions = findViewById(R.id.rgOptions);
        btnNext = findViewById(R.id.btnNext);

        progressBar.setMax(questions.length);
        rgOptions.setOnCheckedChangeListener((group, checkedId) -> btnNext.setEnabled(true));
        btnNext.setOnClickListener(v -> handleNextQuestion());

        showQuestion();
    }

    private void showQuestion() {
        progressBar.setProgress(currentQuestionIndex + 1);
        tvQuestionCount.setText("Câu hỏi " + (currentQuestionIndex + 1) + "/" + questions.length);
        tvQuestionContent.setText(questions[currentQuestionIndex]);
        rgOptions.clearCheck();
        btnNext.setEnabled(false);
        btnNext.setText(currentQuestionIndex == questions.length - 1 ? "HOÀN THÀNH" : "TIẾP THEO");
    }

    private void handleNextQuestion() {
        int selectedId = rgOptions.getCheckedRadioButtonId();
        int score = 0;
        if (selectedId == R.id.rbOption5) score = 5;
        else if (selectedId == R.id.rbOption4) score = 4;
        else if (selectedId == R.id.rbOption3) score = 3;
        else if (selectedId == R.id.rbOption2) score = 2;
        else if (selectedId == R.id.rbOption1) score = 1;

        scores[currentQuestionIndex] = score;

        if (currentQuestionIndex < questions.length - 1) {
            currentQuestionIndex++;
            showQuestion();
        } else {
            calculateAndSaveResult();
        }
    }

    private void calculateAndSaveResult() {
        int n = calculateTraitScore(new int[]{0, 5, 10}, new int[]{15});
        int e = calculateTraitScore(new int[]{1, 6, 16}, new int[]{11});
        int o = calculateTraitScore(new int[]{2, 7, 17}, new int[]{12});
        int a = calculateTraitScore(new int[]{3, 8, 18}, new int[]{13});
        int c = calculateTraitScore(new int[]{4, 9, 19}, new int[]{14});

        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");

        BigFiveResult result = new BigFiveResult(username, System.currentTimeMillis(), o, c, e, a, n);
        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            db.bigFiveResultDao().insert(result);
            runOnUiThread(() -> showResultDialog(o, c, e, a, n));
        });
    }

    private int calculateTraitScore(int[] positiveIndices, int[] reverseIndices) {
        float sum = 0;
        for (int i : positiveIndices) sum += scores[i];
        for (int i : reverseIndices) sum += (6 - scores[i]);
        return Math.round((sum / (positiveIndices.length + reverseIndices.length)) * 20);
    }

    private void showResultDialog(int o, int c, int e, int a, int n) {
        new AlertDialog.Builder(this)
                .setTitle("Kết Quả Big Five")
                .setMessage("🌟 Sẵn sàng trải nghiệm: " + o + "%\n" +
                        "💼 Sự tận tâm: " + c + "%\n" +
                        "🗣️ Sự hướng ngoại: " + e + "%\n" +
                        "🤝 Sự dễ chịu: " + a + "%\n" +
                        "🧠 Nhạy cảm cảm xúc: " + n + "%")
                .setPositiveButton("Xong", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}
