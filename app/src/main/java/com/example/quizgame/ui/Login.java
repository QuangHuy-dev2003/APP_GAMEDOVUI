package com.example.quizgame.ui;

import android.content.SharedPreferences;
import android.content.Context;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.Button;
import com.example.quizgame.data.AuthDAO;

import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;

import android.os.Bundle;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quizgame.R;

public class Login extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        EditText txtEmail = findViewById(R.id.txtEmail);
        EditText txtPassword = findViewById(R.id.editTextTextPassword2);
        Button btnLogin = findViewById(R.id.btnLogin);
        ImageView iconCheMatKhau = findViewById(R.id.imageView2);
        Button btnRegister = findViewById(R.id.btnRegister);

        AuthDAO authDAO = new AuthDAO(this);
        com.example.quizgame.data.LoginSessionDao loginSessionDao = new com.example.quizgame.data.LoginSessionDao(this);

        // Khôi phục toggle ẩn/hiện mật khẩu với ImageView
        final boolean[] isPasswordVisible = {false};
        iconCheMatKhau.setOnClickListener(v -> {
            if (isPasswordVisible[0]) {
                txtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                iconCheMatKhau.setImageResource(R.drawable.eye_slash_svgrepo_com);
            } else {
                txtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                iconCheMatKhau.setImageResource(R.drawable.eye_svgrepo_com);
            }
            isPasswordVisible[0] = !isPasswordVisible[0];
            txtPassword.setSelection(txtPassword.getText().length());
        });

        // Xử lý đăng nhập
        btnLogin.setOnClickListener(v -> {
            String email = txtEmail.getText().toString().trim();
            String password = txtPassword.getText().toString();
            if (email.isEmpty()) {
                showCustomToast("Email không được để trống", false);
                return;
            }
            // Regex email cơ bản
            java.util.regex.Pattern EMAIL_PATTERN = java.util.regex.Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                showCustomToast("Email không hợp lệ", false);
                return;
            }
            if (password.isEmpty()) {
                showCustomToast("Mật khẩu không được để trống", false);
                return;
            }
            String userId = authDAO.loginByEmail(email, password);
            if (userId != null) {
                // Tạo phiên trong DB và lưu token vào SharedPreferences
                String token = loginSessionDao.createSession(userId, 7L * 24 * 60 * 60 * 1000); // 7 ngày
                SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                // Lấy username và role để lưu cùng lúc
                String username = authDAO.getUsernameById(userId);
                String userRole = authDAO.getUserRoleById(userId);
                prefs.edit()
                        .putString("auth_token", token)
                        .putString("user_id", userId)
                        .putString("username", username)
                        .putString("user_role", userRole)
                        .apply();
                com.example.quizgame.util.CustomToast.showSuccess(this, "Đăng nhập thành công!");
                
                // Kiểm tra role để chuyển hướng phù hợp
                if ("ADMIN".equals(userRole)) {
                    // Chuyển đến Admin Dashboard
                    startActivity(new Intent(Login.this, AdminDashboardActivity.class));
                } else {
                    // Chuyển đến MainActivity cho USER
                    startActivity(new Intent(Login.this, MainActivity.class));
                }
                finish();
            } else {
                com.example.quizgame.util.CustomToast.showError(this, "Sai email hoặc mật khẩu!");
            }
        });

        // Chuyển sang màn hình đăng ký khi bấm nút Đăng Ký
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, Register.class));
            finish();
        });
    }

    // Giữ method cũ để tránh lỗi gọi cũ ở nơi khác (nếu có)
    private void showCustomToast(String message, boolean isSuccess) {
        if (isSuccess) com.example.quizgame.util.CustomToast.showSuccess(this, message);
        else com.example.quizgame.util.CustomToast.showError(this, message);
    }
}