package com.example.quizgame.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizgame.R;
import com.example.quizgame.model.AnswerOption;

import java.util.ArrayList;
import java.util.List;

public class AnswerAdapter extends RecyclerView.Adapter<AnswerAdapter.VH> {

    public interface OnAnswerClick {
        void onAnswer(AnswerOption option, int position);
    }

    private final List<AnswerOption> data = new ArrayList<>();
    private final OnAnswerClick listener;

    // trạng thái khi chấm: -1 = chưa chấm; >=0 = index được chọn
    private int selectedIndex = -1;
    private int correctIndex = -1;
    private boolean locked = false;

    public AnswerAdapter(OnAnswerClick listener) {
        this.listener = listener;
    }

    public void submit(List<AnswerOption> items) {
        data.clear();
        data.addAll(items);
        selectedIndex = -1;
        correctIndex = -1;
        locked = false;
        notifyDataSetChanged();
    }

    public void markResult(int selected, int correct) {
        selectedIndex = selected;
        correctIndex = correct;
        locked = true;
        notifyDataSetChanged();
    }

    public void lock() {
        locked = true;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_answer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        AnswerOption op = data.get(pos);
        h.tvIndex.setText(String.valueOf((char) ('A' + pos)));
        h.tvContent.setText(op.content);

        // reset background
        h.container.setBackgroundResource(R.drawable.bg_answer_default);
        h.container.setEnabled(!locked);

        if (locked) {
            if (pos == correctIndex) {
                h.container.setBackgroundResource(R.drawable.bg_answer_correct);
            } else if (pos == selectedIndex) {
                h.container.setBackgroundResource(R.drawable.bg_answer_wrong);
            } else {
                // không chọn và cũng không đúng => hơi tối đi
                h.container.setAlpha(0.7f);
            }
        } else {
            h.container.setAlpha(1f);
        }

        h.container.setOnClickListener(v -> {
            if (locked) return;
            listener.onAnswer(op, pos);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        View container;
        TextView tvIndex;
        TextView tvContent;

        VH(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.container);
            tvIndex = itemView.findViewById(R.id.tvIndex);
            tvContent = itemView.findViewById(R.id.tvContent);
        }
    }
}