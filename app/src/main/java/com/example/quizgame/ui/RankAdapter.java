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
import android.widget.ImageView;
import java.util.List;

public class RankAdapter extends RecyclerView.Adapter<RankAdapter.RankViewHolder> {
    private final List<RankItem> rankItems;
    private final Context context;

    public RankAdapter(Context context, List<RankItem> rankItems) {
        this.context = context;
        this.rankItems = rankItems;
    }

    @NonNull
    @Override
    public RankViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rank, parent, false);
        return new RankViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RankViewHolder holder, int position) {
        RankItem item = rankItems.get(position);
        
        // Hiển thị thông tin cơ bản
        holder.tvRankNumber.setText(String.valueOf(item.rank));
        holder.tvUsername.setText(item.username);
        holder.tvScore.setText(String.format("%,d điểm", item.totalScore));
        holder.tvAccuracy.setText(String.format("%.1f%%", item.accuracy));
        
        // Thiết lập avatar mặc định
        holder.imgAvatar.setImageResource(R.drawable.ic_default_avatar);
        
        // Xử lý đặc biệt cho top 3
        if (item.rank <= 3) {
            setupTopThreeItem(holder, item.rank);
        } else {
            setupNormalItem(holder);
        }
    }

    private void setupTopThreeItem(RankViewHolder holder, int rank) {
        // Hiển thị icon đặc biệt
        holder.tvRankIcon.setVisibility(View.VISIBLE);
        holder.layoutBadge.setVisibility(View.VISIBLE);
        
        // Thiết lập màu sắc và icon theo hạng
        switch (rank) {
            case 1:
                holder.tvRankIcon.setText("🥇");
                holder.tvBadgeText.setText("🥇");
                holder.tvBadgeLabel.setText("VÔ ĐỊCH");
                holder.cardView.setCardBackgroundColor(Color.parseColor("#FFD700"));
                break;
            case 2:
                holder.tvRankIcon.setText("🥈");
                holder.tvBadgeText.setText("🥈");
                holder.tvBadgeLabel.setText("Á QUÂN");
                holder.cardView.setCardBackgroundColor(Color.parseColor("#C0C0C0"));
                break;
            case 3:
                holder.tvRankIcon.setText("🥉");
                holder.tvBadgeText.setText("🥉");
                holder.tvBadgeLabel.setText("HẠNG BA");
                holder.cardView.setCardBackgroundColor(Color.parseColor("#CD7F32"));
                break;
        }
        
        // Tăng kích thước cho top 3
        holder.cardView.setCardElevation(12f);
    }

    private void setupNormalItem(RankViewHolder holder) {
        // Ẩn các element đặc biệt
        holder.tvRankIcon.setVisibility(View.GONE);
        holder.layoutBadge.setVisibility(View.GONE);
        
        // Thiết lập màu mặc định
        holder.cardView.setCardBackgroundColor(Color.parseColor("#4A90E2"));
        holder.cardView.setCardElevation(6f);
    }

    @Override
    public int getItemCount() {
        return rankItems.size();
    }

    public static class RankViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvRankNumber;
        TextView tvRankIcon;
        ImageView imgAvatar;
        TextView tvUsername;
        TextView tvScore;
        TextView tvAccuracy;
        LinearLayout layoutRank;
        LinearLayout layoutBadge;
        TextView tvBadgeText;
        TextView tvBadgeLabel;

        public RankViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvRankNumber = itemView.findViewById(R.id.tvRankNumber);
            tvRankIcon = itemView.findViewById(R.id.tvRankIcon);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvAccuracy = itemView.findViewById(R.id.tvAccuracy);
            layoutRank = itemView.findViewById(R.id.layoutRank);
            layoutBadge = itemView.findViewById(R.id.layoutBadge);
            tvBadgeText = itemView.findViewById(R.id.tvBadgeText);
            tvBadgeLabel = itemView.findViewById(R.id.tvBadgeLabel);
        }
    }

    // Model class cho item xếp hạng
    public static class RankItem {
        public final int rank;
        public final String username;
        public final int totalScore;
        public final int totalQuestions;
        public final int correctAnswers;
        public final float accuracy;
        public final long lastActive;

        public RankItem(int rank, String username, int totalScore, int totalQuestions, 
                       int correctAnswers, long lastActive) {
            this.rank = rank;
            this.username = username;
            this.totalScore = totalScore;
            this.totalQuestions = totalQuestions;
            this.correctAnswers = correctAnswers;
            this.lastActive = lastActive;
            this.accuracy = totalQuestions > 0 ? (float) correctAnswers / totalQuestions * 100 : 0;
        }
    }
}
