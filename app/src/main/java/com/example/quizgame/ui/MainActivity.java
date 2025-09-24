package com.example.quizgame.ui;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.quizgame.R;
import com.example.quizgame.db.QuizDbHelper;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;
import com.example.quizgame.db.QuizDbHelper;
import com.example.quizgame.util.CustomToast;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.UUID;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Kiểm tra phiên đăng nhập trước khi render
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String token = prefs.getString("auth_token", null);
        if (token == null || !new com.example.quizgame.data.LoginSessionDao(this).touch(token)) {
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        QuizDbHelper quizDbHelper = new QuizDbHelper(this);
        SQLiteDatabase db = quizDbHelper.getWritableDatabase();
        Log.d("DB_PATH", "DB path: " + db.getPath());
        // Bottom nav
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // fragment mặc định
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
        
        

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();
            if (id == R.id.nav_home)      f = new HomeFragment();
            else if (id == R.id.nav_rank) f = new RankFragment();
            else if (id == R.id.nav_profile) f = new ProfileFragment();
            return loadFragment(f);
        });
    }

    private boolean loadFragment(Fragment f) {
        if (f == null) return false;
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nav_host_fragment, f)
                .commit();
        return true;
    }
    
  
}


