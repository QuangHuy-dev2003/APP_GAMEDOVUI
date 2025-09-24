package com.example.quizgame.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.data.CategoryDao;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private final List<CategoryDao.Category> categories;
    private int selectedIndex = -1;
    private final Context context;

    public CategoryAdapter(Context context, List<CategoryDao.Category> categories) {
        this.context = context;
        this.categories = categories;
    }

    public int getSelectedId() {
        if (selectedIndex >= 0 && selectedIndex < categories.size()) {
            return categories.get(selectedIndex).id;
        }
        return -1;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryDao.Category category = categories.get(position);
        holder.tvName.setText(category.name);
        boolean selected = position == selectedIndex;
        
        // Sử dụng drawable thay vì màu đơn
        if (selected) {
            holder.linearLayout.setBackgroundResource(R.drawable.card_category_selected);
        } else {
            holder.linearLayout.setBackgroundResource(R.drawable.card_category_background);
        }
        
        holder.tvName.setTextColor(Color.WHITE);
        holder.cardView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;
            
            int oldIndex = selectedIndex;
            selectedIndex = currentPosition;
            if (oldIndex >= 0) notifyItemChanged(oldIndex);
            notifyItemChanged(selectedIndex);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName;
        LinearLayout linearLayout;
        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvName = itemView.findViewById(R.id.tvCategoryName);
            linearLayout = itemView.findViewById(R.id.linearLayout);
        }
    }
}

