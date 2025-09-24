package com.example.quizgame.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.CategoryDao;
import java.util.List;

public class CategoryManagementAdapter extends RecyclerView.Adapter<CategoryManagementAdapter.CategoryViewHolder> {
    
    private Context context;
    private List<CategoryDao.Category> categories;
    private OnCategoryActionListener listener;
    private CategoryDao categoryDao;
    
    public interface OnCategoryActionListener {
        void onEditCategory(CategoryDao.Category category);
        void onDeleteCategory(CategoryDao.Category category);
        void onViewCategory(CategoryDao.Category category);
    }
    
    public CategoryManagementAdapter(Context context, List<CategoryDao.Category> categories) {
        this.context = context;
        this.categories = categories;
        this.categoryDao = new CategoryDao(context);
    }
    
    public void setOnCategoryActionListener(OnCategoryActionListener listener) {
        this.listener = listener;
    }
    
    public void updateCategories(List<CategoryDao.Category> newCategories) {
        this.categories = newCategories;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_management, parent, false);
        return new CategoryViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryDao.Category category = categories.get(position);
        
        // Set category name
        holder.tvCategoryName.setText(category.name);
        
        // Set category icon (có thể random hoặc theo tên)
        holder.tvCategoryIcon.setText(getCategoryIcon(category.name));
        
        // Set question count
        int questionCount = categoryDao.getQuestionCountByCategory(category.id);
        holder.tvQuestionCount.setText(questionCount + " câu hỏi");
        
        // Set click listeners
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditCategory(category);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteCategory(category);
            }
        });
        
        // Card click để xem chi tiết
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewCategory(category);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return categories.size();
    }
    
    private String getCategoryIcon(String categoryName) {
        // Map category names to icons
        if (categoryName.contains("Địa")) return "🌍";
        if (categoryName.contains("Lịch")) return "📚";
        if (categoryName.contains("Toán")) return "🔢";
        if (categoryName.contains("Lý")) return "⚛️";
        if (categoryName.contains("Hóa")) return "🧪";
        if (categoryName.contains("Sinh")) return "🧬";
        if (categoryName.contains("Văn")) return "📝";
        if (categoryName.contains("Anh")) return "🇬🇧";
        if (categoryName.contains("Tin")) return "💻";
        if (categoryName.contains("Thể")) return "⚽";
        return "📁"; // Default icon
    }
    
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryIcon, tvCategoryName, tvQuestionCount;
        ImageView btnEdit, btnDelete;
        
        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryIcon = itemView.findViewById(R.id.tvCategoryIcon);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvQuestionCount = itemView.findViewById(R.id.tvQuestionCount);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
