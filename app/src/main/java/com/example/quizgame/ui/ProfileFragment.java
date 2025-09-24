package com.example.quizgame.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import com.example.quizgame.R;
import com.example.quizgame.data.AuthDAO;
import com.example.quizgame.data.RankDao;
import com.example.quizgame.util.CustomToast;
import com.example.quizgame.ui.Login;

public class ProfileFragment extends Fragment {
    private TextView txtTenNguoiDung;
    private TextView txtEmail;
    private TextView txtAvatar;
    private TextView txtTotalScore;
    private TextView txtGamesPlayed;
    private TextView txtAccuracy;
    private AppCompatButton btnEditName;
    private AppCompatButton btnAdminDashboard;
    private AppCompatButton btnDangXuat;
    private AuthDAO authDAO;
    private RankDao rankDao;
    private SharedPreferences prefs;
    private String userId;
    private String username;
    private String email;
    private String userRole;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        // Khởi tạo DAO
        authDAO = new AuthDAO(requireContext());
        rankDao = new RankDao(requireContext());
        prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        
        // Lấy thông tin user từ SharedPreferences
        String token = prefs.getString("auth_token", null);
        userId = prefs.getString("user_id", null);
        username = prefs.getString("username", null);
        userRole = prefs.getString("user_role", null);
        if (userId == null && token != null) {
            // Fallback: nếu thiếu userId, thử lấy từ token trong DB
            com.example.quizgame.data.LoginSessionDao sessionDao = new com.example.quizgame.data.LoginSessionDao(requireContext());
            userId = sessionDao.getUserIdByToken(token);
            if (userId != null) {
                // Lưu lại để những lần sau không bị thiếu
                prefs.edit().putString("user_id", userId).apply();
            }
        }
        if (username == null && userId != null) {
            // Fallback: nếu thiếu username, truy vấn theo userId
            username = authDAO.getUsernameById(userId);
            if (username != null) {
                prefs.edit().putString("username", username).apply();
            }
        }
        if (userRole == null && userId != null) {
            // Fallback: nếu thiếu role, truy vấn theo userId
            userRole = authDAO.getUserRoleById(userId);
            if (userRole != null) {
                prefs.edit().putString("user_role", userRole).apply();
            }
        }
        email = (userId != null) ? authDAO.getEmailById(userId) : null;
        
        // Xác thực phiên: token hợp lệ và có userId
        boolean isLoggedIn = false;
        if (token != null) {
            com.example.quizgame.data.LoginSessionDao sessionDao = new com.example.quizgame.data.LoginSessionDao(requireContext());
            isLoggedIn = sessionDao.touch(token);
        }
        if (!isLoggedIn || userId == null || username == null) {
            CustomToast.showError(requireContext(), "Bạn chưa đăng nhập!");
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(requireActivity(), Login.class);
                startActivity(intent);
                requireActivity().finish();
            }, 2000);
        } else {
            initViews(view);
            setupUserInfo();
            setupClickListeners();
            loadUserStats();
        }
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh thống kê mỗi khi quay lại fragment
        if (userId != null && txtTotalScore != null) {
            loadUserStats();
        }
    }

    private void initViews(View view) {
        txtTenNguoiDung = view.findViewById(R.id.txtTenNguoiDung);
        txtEmail = view.findViewById(R.id.txtEmail);
        txtAvatar = view.findViewById(R.id.txtAvatar);
        txtTotalScore = view.findViewById(R.id.txtTotalScore);
        txtGamesPlayed = view.findViewById(R.id.txtGamesPlayed);
        txtAccuracy = view.findViewById(R.id.txtAccuracy);
        btnEditName = view.findViewById(R.id.btnEditName);
        btnAdminDashboard = view.findViewById(R.id.btnAdminDashboard);
        btnDangXuat = view.findViewById(R.id.btnDangXuat);
    }

    private void setupUserInfo() {
        // Kiểm tra views có null không
        if (txtTenNguoiDung == null || txtEmail == null || txtAvatar == null) {
            android.util.Log.e("ProfileFragment", "User info views are null");
            return;
        }
        
        // Hiển thị tên người dùng
        txtTenNguoiDung.setText(username);
        
        // Hiển thị email
        if (email != null) {
            txtEmail.setText(email);
        }
        
        // Tạo avatar từ 2 chữ cái đầu
        String avatarText = generateAvatarText(username);
        txtAvatar.setText(avatarText);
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

    private void setupClickListeners() {
        // Kiểm tra views có null không
        if (btnEditName == null || btnDangXuat == null) {
            android.util.Log.e("ProfileFragment", "Button views are null");
            return;
        }
        
        // Xử lý đổi tên
        btnEditName.setOnClickListener(v -> showEditNameDialog());
        
        // Xử lý Admin Dashboard (chỉ hiển thị nếu là ADMIN)
        if (btnAdminDashboard != null) {
            if (isAdmin()) {
                btnAdminDashboard.setVisibility(View.VISIBLE);
                btnAdminDashboard.setOnClickListener(v -> {
                    Intent intent = new Intent(requireActivity(), AdminDashboardActivity.class);
                    startActivity(intent);
                });
            } else {
                btnAdminDashboard.setVisibility(View.GONE);
            }
        }
        
        // Xử lý đăng xuất với custom dialog
        btnDangXuat.setOnClickListener(v -> showLogoutDialog());
    }

    private void showEditNameDialog() {
        // Kiểm tra views có null không
        if (txtTenNguoiDung == null || txtAvatar == null) {
            android.util.Log.e("ProfileFragment", "Edit name views are null");
            return;
        }
        
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_name, null);
        EditText etNewName = dialogView.findViewById(R.id.etNewName);
        etNewName.setText(username);
        etNewName.setSelection(username.length());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create();

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String newName = etNewName.getText().toString().trim();
            if (TextUtils.isEmpty(newName)) {
                CustomToast.showError(requireContext(), "Tên không được để trống!");
                return;
            }
            if (newName.equals(username)) {
                CustomToast.showWarning(requireContext(), "Tên mới giống tên hiện tại!");
                return;
            }
            if (newName.length() < 2) {
                CustomToast.showError(requireContext(), "Tên phải có ít nhất 2 ký tự!");
                return;
            }
            
            // Cập nhật tên trong SharedPreferences
            prefs.edit().putString("username", newName).apply();
            username = newName;
            
            // Cập nhật giao diện
            txtTenNguoiDung.setText(username);
            txtAvatar.setText(generateAvatarText(username));
            
            CustomToast.showSuccess(requireContext(), "Đổi tên thành công!");
            dialog.dismiss();
        });

        dialog.show();
    }

    private void loadUserStats() {
        // Kiểm tra views có null không
        if (txtTotalScore == null || txtGamesPlayed == null || txtAccuracy == null) {
            android.util.Log.e("ProfileFragment", "Views are null, cannot load stats");
            return;
        }
        
        // Load thống kê từ database
        try {
            // Lấy thống kê từ bảng user_stats_total
            int totalScore = rankDao.getTotalScoreByUserId(userId);
            int gamesPlayed = rankDao.getGamesPlayedByUserId(userId);
            float accuracy = rankDao.getAccuracyByUserId(userId);
            
            // Hiển thị dữ liệu với format đẹp
            txtTotalScore.setText(String.format("%,d", totalScore));
            txtGamesPlayed.setText(String.valueOf(gamesPlayed));
            txtAccuracy.setText(String.format("%.1f%%", accuracy));
            
            // Log để debug
            android.util.Log.d("ProfileFragment", "Stats loaded for user " + userId + 
                " - Score: " + totalScore + ", Games: " + gamesPlayed + ", Accuracy: " + accuracy + "%");
                
        } catch (Exception e) {
            // Nếu có lỗi, hiển thị 0 và log lỗi
            android.util.Log.e("ProfileFragment", "Error loading stats for user " + userId + ": " + e.getMessage());
            txtTotalScore.setText("0");
            txtGamesPlayed.setText("0");
            txtAccuracy.setText("0%");
        }
    }

    /**
     * Hiển thị custom dialog đăng xuất
     */
    private void showLogoutDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_logout, null);
        
        // Tạo dialog với custom view
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(dialogView);
        dialog.setCancelable(true);
        
        // Thiết lập kích thước dialog
        dialog.getWindow().setLayout(
            (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Xử lý nút hủy
        dialogView.findViewById(R.id.btnCancelLogout).setOnClickListener(v -> {
            dialog.dismiss();
        });
        
        // Xử lý nút xác nhận đăng xuất
        dialogView.findViewById(R.id.btnConfirmLogout).setOnClickListener(v -> {
            dialog.dismiss();
            performLogout();
        });
        
        // Hiển thị dialog
        dialog.show();
    }

    /**
     * Thực hiện đăng xuất
     */
    private void performLogout() {
        try {
            // Thu hồi token trong DB trước khi xóa prefs
            String token = prefs.getString("auth_token", null);
            if (token != null) {
                try {
                    com.example.quizgame.data.LoginSessionDao sessionDao = new com.example.quizgame.data.LoginSessionDao(requireContext());
                    sessionDao.revoke(token);
                } catch (Exception ignored) {}
            }
            // Xóa dữ liệu đăng nhập
            prefs.edit().clear().apply();
            
            // Hiển thị thông báo thành công
            CustomToast.showSuccess(requireContext(), "Đăng xuất thành công!");
            
            // Chuyển về màn hình login sau 1.5s
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(requireActivity(), Login.class);
                startActivity(intent);
                requireActivity().finish();
            }, 1500);
            
        } catch (Exception e) {
            android.util.Log.e("ProfileFragment", "Error during logout: " + e.getMessage());
            CustomToast.showError(requireContext(), "Có lỗi xảy ra khi đăng xuất!");
        }
    }

    /**
     * Kiểm tra xem user có phải ADMIN không
     */
    private boolean isAdmin() {
        return "ADMIN".equals(userRole);
    }

    /**
     * Method helper để test - tạo dữ liệu mẫu cho user hiện tại
     * Chỉ dùng để test, có thể xóa sau
     */
    private void createSampleStats() {
        try {
            // Tạo dữ liệu mẫu cho user hiện tại
            rankDao.updateUserStats(userId, 10, 8, 150);
            android.util.Log.d("ProfileFragment", "Sample stats created for user: " + userId);
            loadUserStats(); // Refresh ngay sau khi tạo
        } catch (Exception e) {
            android.util.Log.e("ProfileFragment", "Error creating sample stats: " + e.getMessage());
        }
    }
}