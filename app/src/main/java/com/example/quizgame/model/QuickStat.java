package com.example.quizgame.model;

public class QuickStat {
    public final String topicName;
    public final String level;
    public final int correctCount;
    public final int totalCount;

    public QuickStat(String topicName, String level, int correctCount, int totalCount) {
        this.topicName = topicName;
        this.level = level;
        this.correctCount = correctCount;
        this.totalCount = totalCount;
    }
}


