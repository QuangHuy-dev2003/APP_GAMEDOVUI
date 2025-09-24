package com.example.quizgame.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quizgame.db.QuizDbHelper;
import com.example.quizgame.model.QuickStat;
import java.util.ArrayList;
import java.util.List;

public class SessionDao {
    private final QuizDbHelper dbHelper;

    public SessionDao(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    // Lưu session mới
    public String saveSession(String userId, int totalQuestions, int correctCount, int score, String mode) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long startTime = System.currentTimeMillis();
        long endTime = System.currentTimeMillis();
        
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("started_at", startTime);
        values.put("ended_at", endTime);
        values.put("total_questions", totalQuestions);
        values.put("correct_count", correctCount);
        values.put("score", score);
        values.put("mode", mode);
        long rowId = db.insert("user_sessions", null, values);
        
        // Cập nhật thống kê tổng
        updateUserStatsTotal(db, userId, totalQuestions, correctCount, score);
        
        return String.valueOf(rowId);
    }
    
    // Lưu chi tiết câu trả lời vào session_answers
    public void saveSessionAnswers(String sessionId, List<SessionAnswer> answers) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        for (SessionAnswer answer : answers) {
            ContentValues values = new ContentValues();
            values.put("id", java.util.UUID.randomUUID().toString());
            values.put("session_id", sessionId);
            values.put("question_id", answer.questionId);
            values.put("answer_id", answer.answerId);
            values.put("is_correct", answer.isCorrect ? 1 : 0);
            values.put("response_ms", answer.responseMs);
            values.put("answered_at", answer.answeredAt);
            db.insert("session_answers", null, values);
        }
    }
    
    // Cập nhật thống kê tổng của user
    private void updateUserStatsTotal(SQLiteDatabase db, String userId, int questionsAnswered, int correctAnswers, int score) {
        // Kiểm tra xem user đã có thống kê chưa
        Cursor cursor = db.rawQuery("SELECT total_questions, correct_answers, total_score FROM user_stats_total WHERE user_id = ?", new String[]{userId});
        
        ContentValues values = new ContentValues();
        if (cursor.moveToFirst()) {
            // Cập nhật thống kê hiện có
            int currentQuestions = cursor.getInt(0);
            int currentCorrect = cursor.getInt(1);
            int currentScore = cursor.getInt(2);
            
            values.put("total_questions", currentQuestions + questionsAnswered);
            values.put("correct_answers", currentCorrect + correctAnswers);
            values.put("total_score", currentScore + score);
            values.put("last_active", System.currentTimeMillis());
            
            db.update("user_stats_total", values, "user_id = ?", new String[]{userId});
        } else {
            // Tạo thống kê mới
            values.put("user_id", userId);
            values.put("total_questions", questionsAnswered);
            values.put("correct_answers", correctAnswers);
            values.put("total_score", score);
            values.put("last_active", System.currentTimeMillis());
            
            db.insert("user_stats_total", null, values);
        }
        cursor.close();
    }

    // Lấy session gần nhất của user
    public SessionSummary getLatestSession(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, started_at, ended_at, total_questions, correct_count, score, mode FROM user_sessions WHERE user_id = ? ORDER BY ended_at DESC LIMIT 1", new String[]{userId});
        SessionSummary summary = null;
        if (c.moveToFirst()) {
            summary = new SessionSummary(
                c.getString(0), c.getLong(1), c.getLong(2),
                c.getInt(3), c.getInt(4), c.getInt(5), c.getString(6)
            );
        }
        c.close();
        return summary;
    }

    public static class SessionSummary {
        public final String id;
        public final long startedAt, endedAt;
        public final int totalQuestions, correctCount, score;
        public final String mode;
        public SessionSummary(String id, long startedAt, long endedAt, int totalQuestions, int correctCount, int score, String mode) {
            this.id = id; this.startedAt = startedAt; this.endedAt = endedAt;
            this.totalQuestions = totalQuestions; this.correctCount = correctCount; this.score = score; this.mode = mode;
        }
    }

    /**
     * Lấy thống kê theo chủ đề và độ khó từ bảng session_answers kết hợp questions, categories.
     * Trả về top N mục có tổng câu trả lời nhiều nhất.
     */
    public List<QuickStat> getQuickStatsByTopicAndLevel(String userId, int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.name AS topic, q.level, " +
                "SUM(sa.is_correct) AS correctCount, COUNT(sa.id) AS totalCount " +
                "FROM session_answers sa " +
                "JOIN user_sessions us ON us.id = sa.session_id " +
                "JOIN questions q ON q.id = sa.question_id " +
                "JOIN question_categories qc ON qc.question_id = q.id " +
                "JOIN categories c ON c.id = qc.category_id " +
                "WHERE us.user_id = ? " +
                "GROUP BY c.name, q.level " +
                "ORDER BY totalCount DESC " +
                "LIMIT ?";
        Cursor cursor = db.rawQuery(sql, new String[]{userId, String.valueOf(limit)});
        List<QuickStat> result = new ArrayList<>();
        while (cursor.moveToNext()) {
            String topic = cursor.getString(0);
            String level = cursor.getString(1);
            int correct = cursor.getInt(2);
            int total = cursor.getInt(3);
            result.add(new QuickStat(topic, level, correct, total));
        }
        cursor.close();
        return result;
    }

    // Lấy 6 lượt chơi gần nhất: suy diễn topic/level từ câu đầu tiên của mỗi lượt
    public List<QuickStat> getRecentSessionStats(String userId, int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "WITH recent AS (" +
                "  SELECT id, ended_at FROM user_sessions WHERE user_id = ? ORDER BY ended_at DESC LIMIT ?" +
                "), first_q AS (" +
                "  SELECT sa.session_id, MIN(sa.answered_at) AS first_time" +
                "  FROM session_answers sa JOIN recent r ON r.id = sa.session_id GROUP BY sa.session_id" +
                "), first_info AS (" +
                "  SELECT sa.session_id, q.level AS level, c.name AS topic" +
                "  FROM session_answers sa" +
                "  JOIN first_q fq ON fq.session_id = sa.session_id AND fq.first_time = sa.answered_at" +
                "  JOIN questions q ON q.id = sa.question_id" +
                "  JOIN question_categories qc ON qc.question_id = q.id" +
                "  JOIN categories c ON c.id = qc.category_id" +
                "), agg AS (" +
                "  SELECT sa.session_id, SUM(sa.is_correct) AS correctCount, COUNT(sa.id) AS totalCount" +
                "  FROM session_answers sa JOIN recent r ON r.id = sa.session_id GROUP BY sa.session_id" +
                ")" +
                " SELECT fi.topic, fi.level, a.correctCount, a.totalCount" +
                " FROM recent r" +
                " JOIN first_info fi ON fi.session_id = r.id" +
                " JOIN agg a ON a.session_id = r.id" +
                " ORDER BY r.ended_at DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{userId, String.valueOf(limit)});
        List<QuickStat> result = new ArrayList<>();
        while (cursor.moveToNext()) {
            String topic = cursor.getString(0);
            String level = cursor.getString(1);
            int correct = cursor.getInt(2);
            int total = cursor.getInt(3);
            result.add(new QuickStat(topic, level, correct, total));
        }
        cursor.close();
        return result;
    }
    
    // Lấy thống kê tổng của user từ bảng user_stats_total
    public UserTotalStats getUserTotalStats(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT total_questions, correct_answers, total_score, last_active FROM user_stats_total WHERE user_id = ?", 
            new String[]{userId}
        );
        
        UserTotalStats stats = null;
        if (cursor.moveToFirst()) {
            stats = new UserTotalStats(
                cursor.getInt(0), // total_questions
                cursor.getInt(1), // correct_answers  
                cursor.getInt(2), // total_score
                cursor.getLong(3) // last_active
            );
        }
        cursor.close();
        return stats;
    }
    
    // Class để lưu thông tin câu trả lời
    public static class SessionAnswer {
        public final String questionId;
        public final String answerId;
        public final boolean isCorrect;
        public final int responseMs;
        public final long answeredAt;
        
        public SessionAnswer(String questionId, String answerId, boolean isCorrect, int responseMs, long answeredAt) {
            this.questionId = questionId;
            this.answerId = answerId;
            this.isCorrect = isCorrect;
            this.responseMs = responseMs;
            this.answeredAt = answeredAt;
        }
    }
    
    // Class để lưu thống kê tổng của user
    public static class UserTotalStats {
        public final int totalQuestions;
        public final int correctAnswers;
        public final int totalScore;
        public final long lastActive;
        
        public UserTotalStats(int totalQuestions, int correctAnswers, int totalScore, long lastActive) {
            this.totalQuestions = totalQuestions;
            this.correctAnswers = correctAnswers;
            this.totalScore = totalScore;
            this.lastActive = lastActive;
        }
    }
}

