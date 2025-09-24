package com.example.quizgame.model;

import java.util.List;

public class QuestionWithAnswers {
    public final String id;
    public final String content;
    public final String level; // "easy" | "hard"
    public final int timeLimitSeconds; // default 5
    public final List<String> categories; // tên/slug để show chip
    public final List<AnswerOption> options;

    public QuestionWithAnswers(String id, String content, String level, int timeLimitSeconds,
                               List<String> categories, List<AnswerOption> options) {
        this.id = id; this.content = content; this.level = level;
        this.timeLimitSeconds = timeLimitSeconds;
        this.categories = categories; this.options = options;
    }
}
