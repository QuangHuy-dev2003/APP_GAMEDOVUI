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
import java.util.List;

public class DifficultyAdapter extends RecyclerView.Adapter<DifficultyAdapter.DifficultyViewHolder> {
    private final List<String> difficulties;
    private int selectedIndex = -1;
    private final Context context;

    public DifficultyAdapter(Context context, List<String> difficulties) {
        this.context = context;
        this.difficulties = difficulties;
    }

    public String getSelected() {
        if (selectedIndex >= 0 && selectedIndex < difficulties.size()) {
            return difficulties.get(selectedIndex);
        }
        return null;
    }

    @NonNull
    @Override
    public DifficultyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_difficulty, parent, false);
        return new DifficultyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DifficultyViewHolder holder, int position) {
        String diff = difficulties.get(position);
        boolean isSelected = position == selectedIndex;
        holder.tvName.setText(diff);
        
        // Thiết lập background dựa trên độ khó và trạng thái selected
        if (isSelected) {
            // Background khi được chọn
            switch (diff) {
                case "Dễ":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_easy_selected);
                    break;
                case "Trung bình":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_medium_selected);
                    break;
                case "Khó":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_hard_selected);
                    break;
                default:
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_easy_selected);
                    break;
            }
        } else {
            // Background bình thường
            switch (diff) {
                case "Dễ":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_easy);
                    break;
                case "Trung bình":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_medium);
                    break;
                case "Khó":
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_hard);
                    break;
                default:
                    holder.linearLayout.setBackgroundResource(R.drawable.card_difficulty_easy);
                    break;
            }
        }
        
        holder.tvName.setTextColor(Color.WHITE);
        holder.cardView.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            int oldIndex = selectedIndex;
            selectedIndex = adapterPos;
            if (oldIndex >= 0) notifyItemChanged(oldIndex);
            notifyItemChanged(selectedIndex);
        });
    }

    @Override
    public int getItemCount() {
        return difficulties.size();
    }

    public static class DifficultyViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName;
        LinearLayout linearLayout;
        public DifficultyViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvName = itemView.findViewById(R.id.tvDifficultyName);
            linearLayout = itemView.findViewById(R.id.linearLayout);
        }
    }
}
