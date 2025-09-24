package com.example.quizgame.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.quizgame.R;
import com.example.quizgame.data.SessionDao;
import com.example.quizgame.data.RankDao;
import com.example.quizgame.util.CustomToast;

public class HomeFragment extends Fragment {
    private TextView tvGreeting;
    private TextView tvUsername;
    private TextView txtAvatarHome;
    private TextView tvTotalStats;
    private TextView tvHomeTotalScore;
    private TextView tvHomeGamesPlayed;
    private TextView tvHomeAccuracy;
    private RecyclerView rvQuickStats;
    private RankDao rankDao;
    private SessionDao sessionDao;
    private SharedPreferences prefs;
    private String userId;
    private String username;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        
        // Khởi tạo DAO
        rankDao = new RankDao(requireContext());
        sessionDao = new SessionDao(requireContext());
        prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        
        // Lấy thông tin user
        userId = prefs.getString("user_id", null);
        username = prefs.getString("username", null);
        
        initViews(root);
        setupClickListeners(root);
        loadUserData();
        
        return root;
    }

    private void initViews(View root) {
        tvGreeting = root.findViewById(R.id.tvGreeting);
        tvUsername = root.findViewById(R.id.tvUsername);
        txtAvatarHome = root.findViewById(R.id.txtAvatarHome);
        tvTotalStats = root.findViewById(R.id.tvTotalStats);
        tvHomeTotalScore = root.findViewById(R.id.tvHomeTotalScore);
        tvHomeGamesPlayed = root.findViewById(R.id.tvHomeGamesPlayed);
        tvHomeAccuracy = root.findViewById(R.id.tvHomeAccuracy);
        rvQuickStats = root.findViewById(R.id.rvQuickStats);
    }

    private void setupClickListeners(View root) {
        // Nút chơi ngay
        root.findViewById(R.id.btnPlayNow).setOnClickListener(v -> {
            if (userId == null || userId.isEmpty()) {
                CustomToast.showError(requireContext(), "Bạn chưa đăng nhập!");
                new Handler().postDelayed(() -> {
                    Intent intent = new Intent(requireActivity(), Login.class);
                    startActivity(intent);
                }, 2000);
            } else {
                // Đã đăng nhập, chuyển sang PlayOptionsFragment
                FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.nav_host_fragment, new PlayOptionsFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            }
        });
    }

    private void loadUserData() {
        if (userId != null && !userId.isEmpty()) {
            // Hiển thị thông tin user
            setupUserInfo();
            
            // Load thống kê
            loadUserStats();
            
            // Load lịch sử gần đây
            loadRecentSessions();
        } else {
            // Chưa đăng nhập
            setupGuestInfo();
        }
    }

    private void setupUserInfo() {
        // Hiển thị tên user
        if (!TextUtils.isEmpty(username)) {
            tvUsername.setText(username);
            // Tạo avatar từ 2 chữ cái đầu
            String avatarText = generateAvatarText(username);
            txtAvatarHome.setText(avatarText);
        } else {
            tvUsername.setText("Người chơi");
            txtAvatarHome.setText("??");
        }
        
        // Thiết lập greeting theo thời gian
        setupGreeting();
    }

    private void setupGuestInfo() {
        tvGreeting.setText("Xin chào!");
        tvUsername.setText("Khách");
        txtAvatarHome.setText("👤");
        tvTotalStats.setText("Đăng nhập để xem thống kê");
        tvHomeTotalScore.setText("0");
        tvHomeGamesPlayed.setText("0");
        tvHomeAccuracy.setText("0%");
    }

    private void setupGreeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            tvGreeting.setText("Chào buổi sáng!");
        } else if (hour < 18) {
            tvGreeting.setText("Chào buổi chiều!");
        } else {
            tvGreeting.setText("Chào buổi tối!");
        }
    }

    private String generateAvatarText(String name) {
        if (TextUtils.isEmpty(name)) return "??";
        String[] words = name.trim().split("\\s+");
        if (words.length >= 2) {
            return (words[0].charAt(0) + "" + words[1].charAt(0)).toUpperCase();
        } else {
            return name.substring(0, Math.min(2, name.length())).toUpperCase();
        }
    }

    private void loadUserStats() {
        try {
            // Load thống kê từ database
            int totalScore = rankDao.getTotalScoreByUserId(userId);
            int gamesPlayed = rankDao.getGamesPlayedByUserId(userId);
            float accuracy = rankDao.getAccuracyByUserId(userId);
            
            // Hiển thị thống kê
            tvHomeTotalScore.setText(String.format("%,d", totalScore));
            tvHomeGamesPlayed.setText(String.valueOf(gamesPlayed));
            tvHomeAccuracy.setText(String.format("%.1f%%", accuracy));
            
            // Hiển thị thống kê tổng quan
            String statsText = String.format(
                "📊 Tổng quan: %d câu hỏi • %d câu đúng (%.1f%%) • %d điểm",
                sessionDao.getUserTotalStats(userId) != null ? sessionDao.getUserTotalStats(userId).totalQuestions : 0,
                sessionDao.getUserTotalStats(userId) != null ? sessionDao.getUserTotalStats(userId).correctAnswers : 0,
                accuracy,
                totalScore
            );
            tvTotalStats.setText(statsText);
            
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error loading stats: " + e.getMessage());
            tvHomeTotalScore.setText("0");
            tvHomeGamesPlayed.setText("0");
            tvHomeAccuracy.setText("0%");
            tvTotalStats.setText("📊 Chưa có thống kê");
        }
    }

    private void loadRecentSessions() {
        try {
            // Setup RecyclerView
            rvQuickStats.setLayoutManager(new LinearLayoutManager(requireContext()));
            QuickStatAdapter quickAdapter = new QuickStatAdapter(requireContext());
            rvQuickStats.setAdapter(quickAdapter);
            
            // Load dữ liệu
            quickAdapter.submit(sessionDao.getRecentSessionStats(userId, 6));
            
        } catch (Exception e) {
            android.util.Log.e("HomeFragment", "Error loading recent sessions: " + e.getMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh dữ liệu khi quay lại fragment
        if (userId != null) {
            loadUserStats();
            loadRecentSessions();
        }
    }
}
