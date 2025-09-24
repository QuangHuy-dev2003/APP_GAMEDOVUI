package com.example.quizgame.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.quizgame.R;
import com.example.quizgame.data.AuthDAO;
import com.example.quizgame.data.RankDao;
import com.example.quizgame.util.CustomToast;
import com.example.quizgame.util.NavigationManager;
import com.google.android.material.navigation.NavigationView;

public class AdminDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView btnMenu;
    private TextView tvAdminName, tvTotalUsers, tvTotalQuestions, tvTotalCategories;
    
    // Action Cards
    private CardView cardDashboard, cardManageCategories, cardManageQuestions, cardStatistics;
    
    // DAOs
    private AuthDAO authDAO;
    private RankDao rankDao;
    private SharedPreferences prefs;
    private String userId, username;
    
    // Navigation Manager
    private NavigationManager navigationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        // Ẩn action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        // Khởi tạo
        initViews();
        initData();
        setupClickListeners();
        loadAdminStats();
        
        // Initialize Navigation Manager
        navigationManager = new NavigationManager(this);
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btnMenu);
        
        // TextViews
        tvAdminName = findViewById(R.id.tvAdminName);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
        tvTotalCategories = findViewById(R.id.tvTotalCategories);
        
        // Action Cards
        cardDashboard = findViewById(R.id.cardDashboard);
        cardManageCategories = findViewById(R.id.cardManageCategories);
        cardManageQuestions = findViewById(R.id.cardManageQuestions);
        cardStatistics = findViewById(R.id.cardStatistics);
    }

    private void initData() {
        // Khởi tạo DAOs
        authDAO = new AuthDAO(this);
        rankDao = new RankDao(this);
        prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        
        // Lấy thông tin admin
        userId = prefs.getString("user_id", null);
        username = prefs.getString("username", "Admin");
        
        // Setup navigation
        navigationView.setNavigationItemSelectedListener(this);
        
        // Setup drawer toggle
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        
        // Setup back press handler
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!navigationManager.handleBackPress()) {
                    finish();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
        
        // Set admin name
        tvAdminName.setText(username);
        
        // Set header admin info
        View headerView = navigationView.getHeaderView(0);
        TextView headerName = headerView.findViewById(R.id.tvAdminName);
        TextView headerEmail = headerView.findViewById(R.id.tvAdminEmail);
        TextView headerAvatar = headerView.findViewById(R.id.tvAdminAvatar);
        
        if (headerName != null) headerName.setText(username);
        if (headerEmail != null) headerEmail.setText(authDAO.getEmailById(userId));
        if (headerAvatar != null) headerAvatar.setText(username.substring(0, 1).toUpperCase());
    }

    private void setupClickListeners() {
        // Menu button
        btnMenu.setOnClickListener(v -> navigationManager.toggleDrawer());
        
        // Action cards
        cardDashboard.setOnClickListener(v -> {
            navigationManager.navigateToDashboard();
        });
        
        cardManageCategories.setOnClickListener(v -> {
            navigationManager.navigateToCategoryManagement();
        });
        
        cardManageQuestions.setOnClickListener(v -> {
            navigationManager.navigateToQuestionManagement();
        });
        
        cardStatistics.setOnClickListener(v -> {
            navigationManager.navigateToStatistics();
        });
    }

    private void loadAdminStats() {
        try {
            com.example.quizgame.data.StatsDao statsDao = new com.example.quizgame.data.StatsDao(this);
            tvTotalUsers.setText(String.valueOf(statsDao.countTotalUsers()));
            tvTotalQuestions.setText(String.valueOf(statsDao.countTotalQuestions()));
            tvTotalCategories.setText(String.valueOf(statsDao.countTotalCategories()));
        } catch (Exception e) {
            android.util.Log.e("AdminDashboard", "Error loading stats: " + e.getMessage());
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.nav_dashboard) {
            navigationManager.navigateToDashboard();
        } else if (id == R.id.nav_manage_categories) {
            navigationManager.navigateToCategoryManagement();
        } else if (id == R.id.nav_manage_questions) {
            navigationManager.navigateToQuestionManagement();
        } else if (id == R.id.nav_statistics) {
            navigationManager.navigateToStatistics();
        } else if (id == R.id.nav_user_management) {
            navigationManager.navigateToUserManagement();
        } else if (id == R.id.nav_system_settings) {
            navigationManager.navigateToSystemSettings();
        } else if (id == R.id.nav_profile) {
            navigationManager.navigateToProfile();
        } else if (id == R.id.nav_logout) {
            performLogout();
        }
        
        return true;
    }

    private void performLogout() {
        try {
            // Thu hồi token trong DB trước khi xóa prefs
            String token = prefs.getString("auth_token", null);
            if (token != null) {
                try {
                    com.example.quizgame.data.LoginSessionDao sessionDao = new com.example.quizgame.data.LoginSessionDao(this);
                    sessionDao.revoke(token);
                } catch (Exception ignored) {}
            }
            
            // Xóa dữ liệu đăng nhập
            prefs.edit().clear().apply();
            
            // Hiển thị thông báo thành công
            CustomToast.showSuccess(this, "Đăng xuất thành công!");
            
            // Chuyển về màn hình login
            Intent intent = new Intent(this, Login.class);
            startActivity(intent);
            finish();
            
        } catch (Exception e) {
            android.util.Log.e("AdminDashboard", "Error during logout: " + e.getMessage());
            CustomToast.showError(this, "Có lỗi xảy ra khi đăng xuất!");
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats khi quay lại
        loadAdminStats();
    }

    
    /**
     * Get NavigationManager for fragments to use
     */
    public NavigationManager getNavigationManager() {
        return navigationManager;
    }
}
