package com.example.quizgame.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.AuthDAO;
import com.example.quizgame.data.CategoryDao;
import com.example.quizgame.util.CustomToast;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryManagementFragment extends Fragment implements CategoryManagementAdapter.OnCategoryActionListener {
    
    // Views
    private ImageView btnMenu, btnAddCategory, btnClearSearch;
    private EditText etSearch;
    private TextView tvCategoryCount, tvPageInfo;
    private RecyclerView rvCategories;
    private LinearLayout layoutPagination;
    private CardView cardEmptyState;
    private ImageView btnPrevPage, btnNextPage;
    private TextView tvCurrentPage;
    
    // Adapter & Data
    private CategoryManagementAdapter adapter;
    private List<CategoryDao.Category> allCategories;
    private List<CategoryDao.Category> filteredCategories;
    private CategoryDao categoryDao;
    private AuthDAO authDAO;
    private SharedPreferences prefs;
    private ExecutorService backgroundExecutor;
    
    // Pagination
    private static final int ITEMS_PER_PAGE = 10;
    private int currentPage = 1;
    private int totalPages = 1;
    
    // Search
    private String currentSearchQuery = "";
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_management, container, false);
        
        initViews(view);
        initData();
        setupClickListeners();
        loadCategories();
        
        return view;
    }
    
    private void initViews(View view) {
        btnMenu = view.findViewById(R.id.btnMenu);
        btnAddCategory = view.findViewById(R.id.btnAddCategory);
        btnClearSearch = view.findViewById(R.id.btnClearSearch);
        etSearch = view.findViewById(R.id.etSearch);
        tvCategoryCount = view.findViewById(R.id.tvCategoryCount);
        tvPageInfo = view.findViewById(R.id.tvPageInfo);
        rvCategories = view.findViewById(R.id.rvCategories);
        layoutPagination = view.findViewById(R.id.layoutPagination);
        cardEmptyState = view.findViewById(R.id.cardEmptyState);
        btnPrevPage = view.findViewById(R.id.btnPrevPage);
        btnNextPage = view.findViewById(R.id.btnNextPage);
        tvCurrentPage = view.findViewById(R.id.tvCurrentPage);
    }
    
    private void initData() {
        categoryDao = new CategoryDao(requireContext());
        authDAO = new AuthDAO(requireContext());
        prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        backgroundExecutor = Executors.newSingleThreadExecutor();
        
        allCategories = new ArrayList<>();
        filteredCategories = new ArrayList<>();
        
        // Setup RecyclerView
        adapter = new CategoryManagementAdapter(requireContext(), filteredCategories);
        adapter.setOnCategoryActionListener(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCategories.setHasFixedSize(true);
        // Disable item change animations to avoid jank when updating list
        rvCategories.setItemAnimator(null);
        rvCategories.setAdapter(adapter);
    }
    
    private void setupClickListeners() {
        // Menu button - Open drawer directly
        btnMenu.setOnClickListener(v -> {
            if (getActivity() != null && getActivity() instanceof AdminDashboardActivity) {
                AdminDashboardActivity adminActivity = (AdminDashboardActivity) getActivity();
                // Use NavigationManager from activity
                adminActivity.getNavigationManager().toggleDrawer();
            }
        });
        
        // Add category button
        btnAddCategory.setOnClickListener(v -> showAddCategoryDialog());
        
        // Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                btnClearSearch.setVisibility(currentSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                filterAndPaginate();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        // Clear search
        btnClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            etSearch.clearFocus();
        });
        
        // Pagination
        btnPrevPage.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                updatePagination();
            }
        });
        
        btnNextPage.setOnClickListener(v -> {
            if (currentPage < totalPages) {
                currentPage++;
                updatePagination();
            }
        });
    }
    
    private void loadCategories() {
        // Load on background thread to avoid blocking UI when opening fragment
        backgroundExecutor.submit(() -> {
            try {
                android.util.Log.d("CategoryManagement", "Loading categories (background)...");
                List<CategoryDao.Category> result = categoryDao.getAllCategories();
                android.util.Log.d("CategoryManagement", "Loaded " + result.size() + " categories");
                new Handler(Looper.getMainLooper()).post(() -> {
                    allCategories.clear();
                    allCategories.addAll(result);
                    filterAndPaginate();
                    updateCategoryCount();
                });
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    android.util.Log.e("CategoryManagement", "Error loading categories: " + e.getMessage());
                    CustomToast.showError(requireContext(), "Lỗi tải danh mục!");
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (backgroundExecutor != null) {
            backgroundExecutor.shutdownNow();
        }
    }
    
    private void filterAndPaginate() {
        // Filter categories based on search query
        filteredCategories.clear();
        if (currentSearchQuery.isEmpty()) {
            filteredCategories.addAll(allCategories);
        } else {
            // Use database search for better performance
            filteredCategories.addAll(categoryDao.searchCategories(currentSearchQuery));
        }
        
        // Calculate pagination
        totalPages = (int) Math.ceil((double) filteredCategories.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;
        
        // Adjust current page if needed
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }
        
        // Get items for current page
        List<CategoryDao.Category> pageItems = getPageItems();
        adapter.updateCategories(pageItems);
        
        // Update UI
        updatePagination();
        updateEmptyState();
    }
    
    private List<CategoryDao.Category> getPageItems() {
        int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, filteredCategories.size());
        
        if (startIndex >= filteredCategories.size()) {
            return new ArrayList<>();
        }
        
        return filteredCategories.subList(startIndex, endIndex);
    }
    
    private void updatePagination() {
        tvCurrentPage.setText(String.valueOf(currentPage));
        tvPageInfo.setText("Trang " + currentPage + "/" + totalPages);
        
        // Show/hide pagination controls
        if (totalPages > 1) {
            layoutPagination.setVisibility(View.VISIBLE);
            btnPrevPage.setEnabled(currentPage > 1);
            btnNextPage.setEnabled(currentPage < totalPages);
        } else {
            layoutPagination.setVisibility(View.GONE);
        }
    }
    
    private void updateCategoryCount() {
        tvCategoryCount.setText(filteredCategories.size() + " danh mục");
        
        // Debug info
        android.util.Log.d("CategoryManagement", "Total categories: " + allCategories.size());
        android.util.Log.d("CategoryManagement", "Filtered categories: " + filteredCategories.size());
        android.util.Log.d("CategoryManagement", "Search query: '" + currentSearchQuery + "'");
    }
    
    private void updateEmptyState() {
        if (filteredCategories.isEmpty()) {
            cardEmptyState.setVisibility(View.VISIBLE);
            rvCategories.setVisibility(View.GONE);
        } else {
            cardEmptyState.setVisibility(View.GONE);
            rvCategories.setVisibility(View.VISIBLE);
        }
    }
    
    private void showAddCategoryDialog() {
        // Test database connection first
        testDatabaseConnection();
        
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_category, null);
        EditText etCategoryName = dialogView.findViewById(R.id.etCategoryName);
        
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();
        
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String categoryName = etCategoryName.getText().toString().trim();
            if (categoryName.isEmpty()) {
                CustomToast.showError(requireContext(), "Tên danh mục không được để trống!");
                return;
            }
            
            // Add category to database
            android.util.Log.d("CategoryManagement", "Attempting to add category: " + categoryName);
            boolean exists = categoryDao.isCategoryExists(categoryName);
            android.util.Log.d("CategoryManagement", "Category exists: " + exists);
            
            if (categoryDao.addCategory(categoryName)) {
                CustomToast.showSuccess(requireContext(), "Thêm danh mục thành công!");
                loadCategories(); // Refresh list
            } else {
                if (exists) {
                    CustomToast.showError(requireContext(), "Tên danh mục đã tồn tại!");
                } else {
                    CustomToast.showError(requireContext(), "Lỗi thêm danh mục!");
                }
            }
            dialog.dismiss();
        });
        
        dialog.show();
    }
    
    // CategoryManagementAdapter.OnCategoryActionListener
    @Override
    public void onEditCategory(CategoryDao.Category category) {
        showEditCategoryDialog(category);
    }
    
    @Override
    public void onDeleteCategory(CategoryDao.Category category) {
        showDeleteConfirmDialog(category);
    }
    
    @Override
    public void onViewCategory(CategoryDao.Category category) {
        CustomToast.showSuccess(requireContext(), "Xem chi tiết: " + category.name);
        // TODO: Navigate to category detail
    }
    
    private void showEditCategoryDialog(CategoryDao.Category category) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_category, null);
        EditText etCategoryName = dialogView.findViewById(R.id.etCategoryName);
        etCategoryName.setText(category.name);
        
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();
        
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String newName = etCategoryName.getText().toString().trim();
            if (newName.isEmpty()) {
                CustomToast.showError(requireContext(), "Tên danh mục không được để trống!");
                return;
            }
            
            // Update category in database
            android.util.Log.d("CategoryManagement", "Attempting to update category: " + category.id + " to " + newName);
            boolean exists = categoryDao.isCategoryExists(newName, String.valueOf(category.id));
            android.util.Log.d("CategoryManagement", "Category exists (excluding current): " + exists);
            
            if (categoryDao.updateCategory(category.id, newName)) {
                CustomToast.showSuccess(requireContext(), "Cập nhật danh mục thành công!");
                loadCategories(); // Refresh list
            } else {
                if (exists) {
                    CustomToast.showError(requireContext(), "Tên danh mục đã tồn tại!");
                } else {
                    CustomToast.showError(requireContext(), "Lỗi cập nhật danh mục!");
                }
            }
            dialog.dismiss();
        });
        
        dialog.show();
    }
    
    private void showDeleteConfirmDialog(CategoryDao.Category category) {
        // Inflate custom dialog layout
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_confirm, null);
        
        // Get views
        TextView tvDeleteMessage = dialogView.findViewById(R.id.tvDeleteMessage);
        TextView tvCategoryName = dialogView.findViewById(R.id.tvCategoryName);
        TextView tvCategoryIcon = dialogView.findViewById(R.id.tvCategoryIcon);
        TextView tvQuestionCount = dialogView.findViewById(R.id.tvQuestionCount);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnDelete = dialogView.findViewById(R.id.btnDelete);
        
        // Set category info
        tvDeleteMessage.setText("Bạn có chắc muốn xóa danh mục \"" + category.name + "\"?");
        tvCategoryName.setText(category.name);
        tvCategoryIcon.setText(getCategoryIcon(category.name));
        
        // Get question count
        int questionCount = categoryDao.getQuestionCountByCategory(category.id);
        tvQuestionCount.setText(questionCount + " câu hỏi");
        
        // Create dialog
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();
        
        // Set click listeners
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnDelete.setOnClickListener(v -> {
            // Delete category from database
            android.util.Log.d("CategoryManagement", "Attempting to delete category: " + category.id + " - " + category.name);
            if (categoryDao.deleteCategory(category.id)) {
                CustomToast.showSuccess(requireContext(), "Đã xóa danh mục: " + category.name);
                loadCategories(); // Refresh list
            } else {
                CustomToast.showError(requireContext(), "Lỗi xóa danh mục!");
            }
            dialog.dismiss();
        });
        
        dialog.show();
    }
    
    private void testDatabaseConnection() {
        try {
            android.util.Log.d("CategoryManagement", "Testing database connection...");
            int totalCount = categoryDao.getTotalCategories();
            android.util.Log.d("CategoryManagement", "Database connection OK. Total categories: " + totalCount);
        } catch (Exception e) {
            android.util.Log.e("CategoryManagement", "Database connection failed: " + e.getMessage());
            CustomToast.showError(requireContext(), "Lỗi kết nối database!");
        }
    }
    
    private String getCategoryIcon(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) return "📚";
        
        String name = categoryName.toLowerCase().trim();
        if (name.contains("toán") || name.contains("math")) return "🔢";
        if (name.contains("lý") || name.contains("physics")) return "⚡";
        if (name.contains("hóa") || name.contains("chemistry")) return "🧪";
        if (name.contains("sinh") || name.contains("biology")) return "🧬";
        if (name.contains("địa") || name.contains("geography")) return "🌍";
        if (name.contains("sử") || name.contains("history")) return "📜";
        if (name.contains("văn") || name.contains("literature")) return "📖";
        if (name.contains("anh") || name.contains("english")) return "🇬🇧";
        if (name.contains("tin") || name.contains("computer")) return "💻";
        if (name.contains("thể") || name.contains("sport")) return "⚽";
        
        return "📚"; // Default icon
    }
}
