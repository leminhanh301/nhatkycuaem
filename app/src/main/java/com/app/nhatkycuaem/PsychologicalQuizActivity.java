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

public class PsychologicalQuizActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView tvQuestionCount, tvQuestionContent;
    private RadioGroup rgOptions;
    private MaterialButton btnNext;

    private String quizType;
    private String[] questions;
    private int currentQuestionIndex = 0;
    private int totalScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psychological_quiz);

        quizType = getIntent().getStringExtra("QUIZ_TYPE");
        if (quizType == null) quizType = "OVERTHINKING";

        initQuestions();

        MaterialToolbar toolbar = findViewById(R.id.toolbarQuiz);
        toolbar.setTitle(quizType.equals("OVERTHINKING") ? "Kiểm tra Overthinking" : "Kiểm tra Cạn kiệt năng lượng");
        toolbar.setNavigationOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressBarQuiz);
        tvQuestionCount = findViewById(R.id.tvQuizQuestionCount);
        tvQuestionContent = findViewById(R.id.tvQuizQuestionContent);
        rgOptions = findViewById(R.id.rgQuizOptions);
        btnNext = findViewById(R.id.btnQuizNext);

        progressBar.setMax(questions.length);

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> btnNext.setEnabled(true));
        btnNext.setOnClickListener(v -> handleNext());

        showQuestion();
    }

    private void initQuestions() {
        if (quizType.equals("OVERTHINKING")) {
            questions = new String[]{
                    "Tôi hay suy nghĩ đi suy nghĩ lại về những lời mình đã nói.",
                    "Tôi thường lo lắng về những chuyện chưa xảy ra.",
                    "Tôi khó đi vào giấc ngủ vì đầu óc không ngừng suy nghĩ.",
                    "Tôi hay tự hỏi 'Nếu như...' về những quyết định trong quá khứ.",
                    "Tôi dành nhiều thời gian để phân tích ẩn ý trong lời nói của người khác.",
                    "Tôi thường cảm thấy kiệt sức vì suy nghĩ quá nhiều.",
                    "Tôi khó có thể tập trung vào hiện tại.",
                    "Tôi hay phóng đại những lỗi lầm nhỏ của mình.",
                    "Tôi thường tìm kiếm sự xác nhận từ người khác.",
                    "Tôi cảm thấy bế tắc khi phải đưa ra lựa chọn."
            };
        } else {
            questions = new String[]{
                    "Tôi cảm thấy kiệt sức ngay cả khi mới bắt đầu ngày mới.",
                    "Tôi không còn hứng thú với những việc mình từng yêu thích.",
                    "Tôi dễ cáu gắt và mất kiên nhẫn với mọi người xung quanh.",
                    "Tôi cảm thấy nỗ lực của mình không mang lại kết quả gì.",
                    "Tôi thường xuyên bị đau đầu hoặc mệt mỏi không rõ nguyên nhân.",
                    "Tôi cảm thấy tách biệt và thờ ơ với công việc/học tập.",
                    "Tôi khó có thể thư giãn ngay cả khi có thời gian rảnh.",
                    "Tôi cảm thấy tương lai mù mịt và thiếu hy vọng.",
                    "Hiệu suất làm việc/học tập của tôi giảm sút.",
                    "Tôi chỉ muốn trốn tránh tất cả mọi việc."
            };
        }
    }

    private void showQuestion() {
        progressBar.setProgress(currentQuestionIndex + 1);
        tvQuestionCount.setText("Câu hỏi " + (currentQuestionIndex + 1) + "/" + questions.length);
        tvQuestionContent.setText(questions[currentQuestionIndex]);
        rgOptions.clearCheck();
        btnNext.setEnabled(false);
        btnNext.setText(currentQuestionIndex == questions.length - 1 ? "XEM KẾT QUẢ" : "TIẾP THEO");
    }

    private void handleNext() {
        int selectedId = rgOptions.getCheckedRadioButtonId();
        int score = 0;
        if (selectedId == R.id.rbQuiz4) score = 4;
        else if (selectedId == R.id.rbQuiz3) score = 3;
        else if (selectedId == R.id.rbQuiz2) score = 2;
        else if (selectedId == R.id.rbQuiz1) score = 1;

        totalScore += score;

        if (currentQuestionIndex < questions.length - 1) {
            currentQuestionIndex++;
            showQuestion();
        } else {
            saveAndShowResult();
        }
    }

    private void saveAndShowResult() {
        SharedPreferences prefs = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String username = prefs.getString("USERNAME", "");
        
        int percent = (totalScore * 100) / (questions.length * 4);
        String resultMessage = getResultText(percent);

        QuizResult result = new QuizResult(username, quizType, percent, resultMessage, System.currentTimeMillis());

        AppDatabase db = AppDatabase.getInstance(this);
        Executors.newSingleThreadExecutor().execute(() -> {
            db.quizResultDao().insert(result);
            runOnUiThread(() -> {
                new AlertDialog.Builder(this)
                        .setTitle("Kết Quả Kiểm Tra")
                        .setMessage("Mức độ: " + percent + "%\n\n" + resultMessage)
                        .setPositiveButton("Ghi lại vào nhật ký", (dialog, which) -> {
                            // Logic mở trang viết nhật ký với kết quả test
                            finish();
                        })
                        .setNegativeButton("Đóng", (dialog, which) -> finish())
                        .setCancelable(false)
                        .show();
            });
        });
    }

    private String getResultText(int percent) {
        if (quizType.equals("OVERTHINKING")) {
            if (percent > 75) return "Bạn đang Overthinking mức độ cao. Tâm trí bạn đang làm việc quá tải, hãy thử thiền hoặc viết ra Hố Đen để giải tỏa.";
            if (percent > 40) return "Bạn có xu hướng suy nghĩ nhiều. Điều này đôi khi tốt nhưng hãy cẩn thận đừng để nó ảnh hưởng đến giấc ngủ.";
            return "Tâm trí bạn khá bình ổn. Bạn biết cách kiểm soát luồng suy nghĩ của mình.";
        } else {
            if (percent > 75) return "Bạn đang bị cạn kiệt năng lượng (Burnout) nghiêm trọng. Hãy nghỉ ngơi ngay lập tức và tìm kiếm sự giúp đỡ nếu cần.";
            if (percent > 40) return "Bạn đang mệt mỏi và thiếu năng lượng. Hãy dành thời gian cho sở thích cá nhân và ngủ đủ giấc.";
            return "Năng lượng của bạn đang ở mức tốt. Hãy tiếp tục duy trì lối sống lành mạnh này.";
        }
    }
}
