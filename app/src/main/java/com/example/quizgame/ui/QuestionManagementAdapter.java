package com.example.quizgame.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quizgame.R;
import com.example.quizgame.model.QuestionWithAnswers;

import java.util.ArrayList;
import java.util.List;

public class QuestionManagementAdapter extends RecyclerView.Adapter<QuestionManagementAdapter.VH> {

    public interface OnQuestionActionListener {
        void onEditQuestion(QuestionWithAnswers question);
        void onDeleteQuestion(QuestionWithAnswers question);
        void onViewQuestion(QuestionWithAnswers question);
    }

    private final Context context;
    private final List<QuestionWithAnswers> questions;
    private OnQuestionActionListener listener;

    public QuestionManagementAdapter(Context context) {
        this.context = context;
        this.questions = new ArrayList<>();
        setHasStableIds(true);
    }

    public void setOnQuestionActionListener(OnQuestionActionListener l) {
        this.listener = l;
    }

    public void updateQuestions(List<QuestionWithAnswers> data) {
        questions.clear();
        questions.addAll(data);
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        try {
            return Long.parseLong(questions.get(position).id);
        } catch (Exception e) {
            return questions.get(position).hashCode();
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_question_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        QuestionWithAnswers q = questions.get(position);
        h.tvTitle.setText(q.content);
        String categories = (q.categories == null || q.categories.isEmpty())
                ? "Không có chủ đề"
                : android.text.TextUtils.join(", ", q.categories);
        String levelVi = "";
        if (q.level != null) {
            if (q.level.equalsIgnoreCase("EASY")) levelVi = "Dễ";
            else if (q.level.equalsIgnoreCase("HARD")) levelVi = "Khó";
            else levelVi = q.level;
        }
        h.tvMeta.setText("Độ khó: " + levelVi + " • Chủ đề: " + categories);
        h.card.setOnClickListener(v -> { if (listener != null) listener.onViewQuestion(q); });
        h.tvEdit.setOnClickListener(v -> { if (listener != null) listener.onEditQuestion(q); });
        h.tvDelete.setOnClickListener(v -> { if (listener != null) listener.onDeleteQuestion(q); });
    }

    @Override
    public int getItemCount() { return questions.size(); }

    static class VH extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvTitle, tvMeta, tvEdit, tvDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.questionCard);
            tvTitle = itemView.findViewById(R.id.tvQuestionTitle);
            tvMeta = itemView.findViewById(R.id.tvQuestionMeta);
            tvEdit = itemView.findViewById(R.id.tvEdit);
            tvDelete = itemView.findViewById(R.id.tvDelete);
        }
    }
}


