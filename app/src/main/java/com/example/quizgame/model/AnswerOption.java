package com.example.quizgame.model;

public class AnswerOption {
    public final String id;
    public final String content;
    public final boolean isCorrect;

    public AnswerOption(String id, String content, boolean isCorrect) {
        this.id = id;
        this.content = content;
        this.isCorrect = isCorrect;
    }
}
