package com.example.quizgame.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quizgame.R;
import com.example.quizgame.data.AuthDAO;

import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;

public class Register extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        EditText txtEmail = findViewById(R.id.txtEmail);
        EditText txtUsername = findViewById(R.id.txtUsername);
        EditText txtPassword = findViewById(R.id.editTextTextPassword2);
        Button btnDangKy = findViewById(R.id.btnDangKy);
        ImageView iconCheMatKhau = findViewById(R.id.iconCheMatKhau);
        Button btnDangNhap = findViewById(R.id.btnDangNhap);

        AuthDAO authDAO = new AuthDAO(this);

        // Xử lý ẩn/hiện mật khẩu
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

        // Xử lý đăng ký
        btnDangKy.setOnClickListener(v -> {
            String email = txtEmail.getText().toString().trim();
            String username = txtUsername.getText().toString().trim();
            String password = txtPassword.getText().toString();
            if (email.isEmpty()) {
                showCustomToast("Email không được để trống", false);
                return;
            }
            if (username.isEmpty()) {
                showCustomToast("Tên đăng nhập không được để trống", false);
                return;
            }
            if (password.length() < 4) {
                showCustomToast("Mật khẩu phải từ 4 ký tự trở lên", false);
                return;
            }
            if (authDAO.isEmailExists(email)) {
                showCustomToast("Email đã tồn tại", false);
                return;
            }
            if (authDAO.isUsernameExists(username)) {
                showCustomToast("Tên đăng nhập đã tồn tại", false);
                return;
            }
            boolean success = authDAO.registerUser(username, email, password);
            if (success) {
                com.example.quizgame.util.CustomToast.showSuccess(this, "Đăng ký thành công!");
                // Chuyển sang màn hình đăng nhập
                startActivity(new Intent(Register.this, Login.class));
                finish();
            } else {
                com.example.quizgame.util.CustomToast.showError(this, "Đăng ký thất bại!");
            }
        });

        // Chuyển sang màn hình đăng nhập khi bấm nút Đăng Nhập
        btnDangNhap.setOnClickListener(v -> {
            startActivity(new Intent(Register.this, Login.class));
            finish();
        });
    }

    private void showCustomToast(String message, boolean isSuccess) {
        if (isSuccess) com.example.quizgame.util.CustomToast.showSuccess(this, message);
        else com.example.quizgame.util.CustomToast.showError(this, message);
    }
}