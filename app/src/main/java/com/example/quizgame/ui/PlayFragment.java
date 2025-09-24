package com.example.quizgame.ui;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.QuestionDao;
import com.example.quizgame.data.SessionDao;
import com.example.quizgame.model.AnswerOption;
import com.example.quizgame.model.QuestionWithAnswers;
import com.example.quizgame.util.CustomToast;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class PlayFragment extends Fragment {

    private TextView tvCounter, tvTime, tvQuestion, tvCategories, tvLevel;
    private ProgressBar progressTime;
    private RecyclerView rv;
    private AnswerAdapter adapter;

    private final List<QuestionWithAnswers> questions = new ArrayList<>();
    private int idx = 0, correctCount = 0, score = 0;
    
    // Danh sách lưu chi tiết câu trả lời để ghi vào DB
    private final List<SessionDao.SessionAnswer> sessionAnswers = new ArrayList<>();
    private long questionStartTime = 0;

    private CountDownTimer timer;
    private ObjectAnimator progressAnim;
    private static final int PROGRESS_MAX = 1000;

    // config
    private static final long NEXT_DELAY_MS = 900;

    private String categoryId = null;
    private String level = "easy";
    private QuestionDao questionDao;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup parent, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_quiz_play, parent, false);
        tvCounter = v.findViewById(R.id.tvCounter);
        tvTime = v.findViewById(R.id.tvTime);
        tvQuestion = v.findViewById(R.id.tvQuestion);
        tvCategories = v.findViewById(R.id.tvCategories);
        tvLevel = v.findViewById(R.id.tvLevel);
        progressTime = v.findViewById(R.id.progressTime);
        rv = v.findViewById(R.id.rvAnswers);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AnswerAdapter(this::onAnswerClicked);
        rv.setAdapter(adapter);

        progressTime.setMax(PROGRESS_MAX);

        // Nhận categoryId và level từ Bundle
        if (getArguments() != null) {
            categoryId = getArguments().getString("categoryId", null);
            level = getArguments().getString("level", "easy");
        }
        questionDao = new QuestionDao(requireContext());
        loadQuestionsFromDb(categoryId, level);
        if (questions.size() > 0) {
            showQuestion(0);
        }
        return v;
    }

    private void loadQuestionsFromDb(@Nullable String categoryId, String level) {
        questions.clear();
        Log.d("PlayFragment", "Loading questions for categoryId=" + categoryId + ", level=" + level);
        if (categoryId != null && level != null) {
            questions.addAll(questionDao.getQuestions(categoryId, level, 10));
        }
        Log.d("PlayFragment", "Questions loaded: " + questions.size());
        if (questions.size() == 0) {
            CustomToast.showError(getContext(), "Không có câu hỏi phù hợp!");
            // Có thể quay lại màn chọn chủ đề hoặc đóng fragment
            if (getActivity() != null) getActivity().getSupportFragmentManager().popBackStack();
            return;
        }
    }

    private void showQuestion(int index) {
        idx = index;
        QuestionWithAnswers q = questions.get(index);
        tvCounter.setText(String.format(Locale.getDefault(), "%d/%d", index+1, questions.size()));
        tvLevel.setText(q.level.toUpperCase(Locale.ROOT));
        tvQuestion.setText(q.content);
        tvCategories.setText(joinCats(q.categories));

        adapter.submit(q.options);
        // Anim alpha khi bind câu mới
        rv.animate().alpha(1f).setDuration(150).start();
        
        // Lưu thời gian bắt đầu câu hỏi
        questionStartTime = System.currentTimeMillis();
        startTimer(q.timeLimitSeconds);
    }

    private String joinCats(List<String> cats) {
        if (cats == null || cats.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String c : cats) sb.append('#').append(c).append(' ');
        return sb.toString().trim();
    }

    private void startTimer(int seconds) {
        cancelTimers();

        tvTime.setText(String.format(Locale.getDefault(), "%02ds", seconds));
        progressTime.setProgress(PROGRESS_MAX);

        // ObjectAnimator cho progress mượt từ 1000 -> 0
        progressAnim = ObjectAnimator.ofInt(progressTime, "progress", PROGRESS_MAX, 0);
        progressAnim.setDuration(seconds * 1000L);
        progressAnim.setInterpolator(null); // linear

        timer = new CountDownTimer(seconds * 1000L, 100) {
            @Override public void onTick(long msLeft) {
                tvTime.setText(String.format(Locale.getDefault(), "%02ds", Math.max(0, (int)Math.ceil(msLeft/1000.0))));
            }
            @Override public void onFinish() {
                timeUp();
            }
        };
        progressAnim.start();
        timer.start();
    }

    private void onAnswerClicked(AnswerOption op, int position) {
        // khoá click
        adapter.lock();
        cancelTimers();

        // Tính thời gian phản hồi
        long responseTime = System.currentTimeMillis() - questionStartTime;
        int responseMs = (int) responseTime;

        int correctIdx = findCorrectIndex();
        if (op.isCorrect) {
            correctCount++;
            score += 100; // m tuỳ chỉnh
        }
        
        // Lưu chi tiết câu trả lời
        QuestionWithAnswers currentQuestion = questions.get(idx);
        String questionId = String.valueOf(currentQuestion.id);
        String answerId = String.valueOf(op.id);
        long answeredAt = System.currentTimeMillis();
        
        SessionDao.SessionAnswer sessionAnswer = new SessionDao.SessionAnswer(
            questionId, answerId, op.isCorrect, responseMs, answeredAt
        );
        sessionAnswers.add(sessionAnswer);
        
        adapter.markResult(position, correctIdx);

        // next
        new Handler().postDelayed(this::goNext, NEXT_DELAY_MS);
    }

    private void timeUp() {
        // hết giờ: đỏ hết + xanh đáp án đúng
        int correctIdx = findCorrectIndex();
        
        // Lưu câu trả lời khi hết giờ (không chọn đáp án nào)
        QuestionWithAnswers currentQuestion = questions.get(idx);
        String questionId = String.valueOf(currentQuestion.id);
        long answeredAt = System.currentTimeMillis();
        int responseMs = (int) (answeredAt - questionStartTime);
        
        SessionDao.SessionAnswer sessionAnswer = new SessionDao.SessionAnswer(
            questionId, null, false, responseMs, answeredAt
        );
        sessionAnswers.add(sessionAnswer);
        
        adapter.markResult(-1, correctIdx); // selected = -1 => các item khác slightly dim
        new Handler().postDelayed(this::goNext, NEXT_DELAY_MS);
    }

    private int findCorrectIndex() {
        List<AnswerOption> ops = currentOptions();
        for (int i = 0; i < ops.size(); i++) if (ops.get(i).isCorrect) return i;
        return -1;
    }

    private List<AnswerOption> currentOptions() { return questions.get(idx).options; }

    private void goNext() {
        if (idx + 1 < questions.size()) {
            showQuestion(idx + 1);
        } else {
            showResultDialog();
        }
    }

    private void showResultDialog() {
        // Lấy userId từ auth_token
        SharedPreferences prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String token = prefs.getString("auth_token", null);
        String userId = "0";
        if (token != null) {
            com.example.quizgame.data.LoginSessionDao loginSessionDao = new com.example.quizgame.data.LoginSessionDao(requireContext());
            String uid = loginSessionDao.getUserIdByToken(token);
            if (uid != null) userId = uid;
        }

        // Save session to DB
        SessionDao sessionDao = new SessionDao(requireContext());
        String sessionId = sessionDao.saveSession(userId, questions.size(), correctCount, score, "play");
        
        // Lưu chi tiết câu trả lời vào DB
        if (!sessionAnswers.isEmpty()) {
            sessionDao.saveSessionAnswers(sessionId, sessionAnswers);
        }

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_result, null, false);
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvSummary = view.findViewById(R.id.tvSummary);
        TextView tvScore = view.findViewById(R.id.tvScore);
        TextView tvAccuracy = view.findViewById(R.id.tvAccuracy);
        view.findViewById(R.id.btnAgain).setOnClickListener(v -> {
            // Reset dữ liệu cho lượt chơi mới
            questions.clear();
            sessionAnswers.clear();
            idx = 0;
            correctCount = 0;
            score = 0;
            
            loadQuestionsFromDb(categoryId, level);
            if (questions.size() > 0) showQuestion(0);
            dialog.dismiss();
        });
        view.findViewById(R.id.btnClose).setOnClickListener(v -> {
            dialog.dismiss();
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, new HomeFragment())
                    .commit();
        });

        // Tính tỷ lệ đúng
        int accuracy = questions.size() > 0 ? (correctCount * 100) / questions.size() : 0;
        
        // Cập nhật giao diện mới
        tvTitle.setText("🎉 Hoàn thành!");
        tvScore.setText(String.valueOf(score));
        tvAccuracy.setText(String.format(Locale.getDefault(), "%d%%", accuracy));
        tvSummary.setText(String.format(Locale.getDefault(),
                "Đúng %d/%d câu • Thời gian: %d phút", correctCount, questions.size(), 2));

        dialog = new AlertDialog.Builder(getContext()).setView(view).create();
        dialog.show();
    }


    private AlertDialog dialog;

    private void cancelTimers() {
        if (timer != null) { timer.cancel(); timer = null; }
        if (progressAnim != null) { progressAnim.cancel(); progressAnim = null; }
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        cancelTimers();
    }
}