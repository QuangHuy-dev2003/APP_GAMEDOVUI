package com.example.quizgame.util;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.util.Log;
import android.view.View;
import android.content.Intent;

import com.example.quizgame.ui.AdminDashboardActivity;
import com.example.quizgame.ui.CategoryManagementFragment;
import com.example.quizgame.ui.QuestionManagementFragment;
import com.example.quizgame.ui.MainActivity;

/**
 * NavigationManager - Quản lý navigation cho Admin Dashboard
 * Tập trung tất cả logic navigation vào một class
 */
public class NavigationManager {
    private static final String TAG = "NavigationManager";
    
    private AdminDashboardActivity activity;
    private DrawerLayout drawerLayout;
    private FragmentManager fragmentManager;
    
    public NavigationManager(AdminDashboardActivity activity) {
        this.activity = activity;
        this.drawerLayout = activity.findViewById(com.example.quizgame.R.id.drawer_layout);
        this.fragmentManager = activity.getSupportFragmentManager();
    }
    
    /**
     * Mở/đóng drawer
     */
    public void toggleDrawer() {
        if (drawerLayout == null) {
            Log.e(TAG, "drawerLayout is null!");
            return;
        }
        
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            Log.d(TAG, "Closing drawer");
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            Log.d(TAG, "Opening drawer");
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }
    
    /**
     * Navigate đến Dashboard
     */
    public void navigateToDashboard() {
        Log.d(TAG, "Navigating to Dashboard");
        
        // Remove all fragments with animation
        clearFragmentStack();
        
        // Show main content with smooth animation
        View mainContent = activity.findViewById(com.example.quizgame.R.id.main_content);
        mainContent.setAlpha(0f);
        mainContent.setVisibility(View.VISIBLE);
        mainContent.animate()
                .alpha(1f)
                .setDuration(300)
                .start();
        
        // Hide fragment container
        View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
        if (fragmentContainer != null) {
            fragmentContainer.setVisibility(View.GONE);
        }
        
        // Close drawer
        drawerLayout.closeDrawer(GravityCompat.START);
    }
    
    /**
     * Navigate đến Category Management
     */
    public void navigateToCategoryManagement() {
        Log.d(TAG, "Navigating to Category Management");
        
        try {
            CategoryManagementFragment fragment = new CategoryManagementFragment();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            // Improve performance to avoid jank during fragment animations
            transaction.setReorderingAllowed(true);
            
            // Add smooth transition animation
            transaction.setCustomAnimations(
                    com.example.quizgame.R.anim.slide_in_right,
                    com.example.quizgame.R.anim.slide_out_left,
                    com.example.quizgame.R.anim.slide_in_left,
                    com.example.quizgame.R.anim.slide_out_right
            );
            
            // Hide main content with animation
            View mainContent = activity.findViewById(com.example.quizgame.R.id.main_content);
            mainContent.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(() -> mainContent.setVisibility(View.GONE))
                    .start();
            
            // Show fragment container and place fragment in it
            View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
            if (fragmentContainer != null) {
                fragmentContainer.setVisibility(View.VISIBLE);
            }
            // Replace to ensure single instance in container
            transaction.replace(com.example.quizgame.R.id.fragment_container, fragment);
            transaction.addToBackStack("category_management");
            transaction.commit();
            
            // Close drawer
            drawerLayout.closeDrawer(GravityCompat.START);
            
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to category management: " + e.getMessage());
        }
    }
    
    /**
     * Navigate đến Question Management
     */
    public void navigateToQuestionManagement() {
        Log.d(TAG, "Navigating to Question Management");
        try {
            QuestionManagementFragment fragment = new QuestionManagementFragment();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.setReorderingAllowed(true);
            transaction.setCustomAnimations(
                    com.example.quizgame.R.anim.slide_in_right,
                    com.example.quizgame.R.anim.slide_out_left,
                    com.example.quizgame.R.anim.slide_in_left,
                    com.example.quizgame.R.anim.slide_out_right
            );

            View mainContent = activity.findViewById(com.example.quizgame.R.id.main_content);
            mainContent.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(() -> mainContent.setVisibility(View.GONE))
                    .start();

            View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
            if (fragmentContainer != null) fragmentContainer.setVisibility(View.VISIBLE);

            transaction.replace(com.example.quizgame.R.id.fragment_container, fragment);
            transaction.addToBackStack("question_management");
            transaction.commit();

            drawerLayout.closeDrawer(GravityCompat.START);
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to question management: " + e.getMessage());
        }
    }
    
    /**
     * Navigate đến Statistics
     */
    public void navigateToStatistics() {
        Log.d(TAG, "Navigating to Statistics");
        try {
            com.example.quizgame.ui.StatisticsFragment fragment = new com.example.quizgame.ui.StatisticsFragment();
            androidx.fragment.app.FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.setReorderingAllowed(true);
            transaction.setCustomAnimations(
                    com.example.quizgame.R.anim.slide_in_right,
                    com.example.quizgame.R.anim.slide_out_left,
                    com.example.quizgame.R.anim.slide_in_left,
                    com.example.quizgame.R.anim.slide_out_right
            );

            View mainContent = activity.findViewById(com.example.quizgame.R.id.main_content);
            mainContent.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(() -> mainContent.setVisibility(View.GONE))
                    .start();

            View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
            if (fragmentContainer != null) fragmentContainer.setVisibility(View.VISIBLE);

            transaction.replace(com.example.quizgame.R.id.fragment_container, fragment);
            transaction.addToBackStack("statistics");
            transaction.commit();

            drawerLayout.closeDrawer(GravityCompat.START);
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to statistics: " + e.getMessage());
        }
    }
    
    /**
     * Navigate đến User Management
     */
    public void navigateToUserManagement() {
        Log.d(TAG, "Navigating to User Management");
        try {
            CustomToast.showWarning(activity, "Chức năng đang được phát triển");
        } catch (Exception e) {
            Log.e(TAG, "Toast failed: " + e.getMessage());
        } finally {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }
    
    /**
     * Navigate đến System Settings
     */
    public void navigateToSystemSettings() {
        Log.d(TAG, "Navigating to System Settings");
        try {
            CustomToast.showWarning(activity, "Chức năng đang được phát triển");
        } catch (Exception e) {
            Log.e(TAG, "Toast failed: " + e.getMessage());
        } finally {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }
    
    /**
     * Navigate đến Profile
     */
    public void navigateToProfile() {
        Log.d(TAG, "Navigating to Profile");
        try {
            Intent intent = new Intent(activity, MainActivity.class);
            activity.startActivity(intent);
            activity.finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to main: " + e.getMessage());
        } finally {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }
    
    /**
     * Handle back press
     */
    public boolean handleBackPress() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (fragmentManager.getBackStackEntryCount() > 0) {
            // Remove fragment and show main content with animation
            fragmentManager.popBackStackImmediate();
            
            // Show main content with smooth animation
            View mainContent = activity.findViewById(com.example.quizgame.R.id.main_content);
            mainContent.setAlpha(0f);
            mainContent.setVisibility(View.VISIBLE);
            mainContent.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start();
            
            // Hide fragment container if no more fragments
            if (fragmentManager.getBackStackEntryCount() == 0) {
                View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
                if (fragmentContainer != null) {
                    fragmentContainer.setVisibility(View.GONE);
                }
            }
            return true;
        }
        return false;
    }
    
    /**
     * Clear all fragments from back stack
     */
    private void clearFragmentStack() {
        while (fragmentManager.getBackStackEntryCount() > 0) {
            fragmentManager.popBackStackImmediate();
        }
        // Ensure fragment container is hidden when stack is cleared
        View fragmentContainer = activity.findViewById(com.example.quizgame.R.id.fragment_container);
        if (fragmentContainer != null) {
            fragmentContainer.setVisibility(View.GONE);
        }
    }
}
