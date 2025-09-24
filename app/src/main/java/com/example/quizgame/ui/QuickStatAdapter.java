package com.example.quizgame.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.model.QuickStat;
import java.util.ArrayList;
import java.util.List;

public class QuickStatAdapter extends RecyclerView.Adapter<QuickStatAdapter.StatViewHolder> {
    private final Context context;
    private final List<QuickStat> items = new ArrayList<>();

    public QuickStatAdapter(Context context) {
        this.context = context;
    }

    public void submit(List<QuickStat> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_quick_stat, parent, false);
        return new StatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
        QuickStat s = items.get(position);
        holder.tvTopic.setText(s.topicName);
        holder.tvLevel.setText(s.level);
        holder.tvCorrect.setText(String.valueOf(s.correctCount));
        holder.tvTotal.setText(String.valueOf(s.totalCount));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StatViewHolder extends RecyclerView.ViewHolder {
        TextView tvTopic, tvLevel, tvCorrect, tvTotal;
        public StatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTopic = itemView.findViewById(R.id.tvTopic);
            tvLevel = itemView.findViewById(R.id.tvLevel);
            tvCorrect = itemView.findViewById(R.id.tvCorrect);
            tvTotal = itemView.findViewById(R.id.tvTotal);
        }
    }
}


