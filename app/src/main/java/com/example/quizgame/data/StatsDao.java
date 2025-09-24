package com.example.quizgame.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quizgame.db.QuizDbHelper;

import java.util.ArrayList;
import java.util.List;

public class StatsDao {
    private final QuizDbHelper dbHelper;

    public StatsDao(Context context) {
        this.dbHelper = new QuizDbHelper(context);
    }

    public int countTotalUsers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM users", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int countTotalQuestions() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM questions WHERE is_active = 1", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int countTotalCategories() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM categories", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int countTotalSessions() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM user_sessions", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public static class LabelValue {
        public final String label;
        public final int value;
        public LabelValue(String label, int value) { this.label = label; this.value = value; }
    }

    // Phân phối câu hỏi theo độ khó
    public List<LabelValue> questionDistributionByLevel() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT level, COUNT(*) FROM questions WHERE is_active = 1 GROUP BY level", null);
        List<LabelValue> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(new LabelValue(c.getString(0), c.getInt(1)));
        }
        c.close();
        return list;
    }

    // Top chủ đề theo số câu hỏi
    public List<LabelValue> topCategoriesByQuestions(int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.name, COUNT(qc.question_id) as cnt FROM categories c " +
                "LEFT JOIN question_categories qc ON qc.category_id = c.id " +
                "GROUP BY c.id ORDER BY cnt DESC LIMIT ?";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(limit)});
        List<LabelValue> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(new LabelValue(c.getString(0), c.getInt(1)));
        }
        c.close();
        return list;
    }

    // DAU 7 ngày gần nhất (user có hoạt động dựa vào user_sessions.last_active hoặc ended_at)
    public List<LabelValue> dailyActiveUsers7d() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // SQLite không có date_trunc, dùng strftime('%Y-%m-%d', ended_at/1000, 'unixepoch')
        String sql = "SELECT day, COUNT(DISTINCT user_id) as dau FROM (" +
                "  SELECT strftime('%Y-%m-%d', ended_at/1000, 'unixepoch') AS day, user_id " +
                "  FROM user_sessions WHERE ended_at IS NOT NULL " +
                ") t GROUP BY day ORDER BY day DESC LIMIT 7";
        Cursor c = db.rawQuery(sql, null);
        List<LabelValue> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(new LabelValue(c.getString(0), c.getInt(1)));
        }
        c.close();
        // đảo ngược để hiển thị từ cũ -> mới
        java.util.Collections.reverse(list);
        return list;
    }

    // DAU N ngày gần nhất
    public List<LabelValue> dailyActiveUsers(int days) {
        if (days <= 0) days = 7;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT day, COUNT(DISTINCT user_id) as dau FROM (" +
                "  SELECT strftime('%Y-%m-%d', ended_at/1000, 'unixepoch') AS day, user_id " +
                "  FROM user_sessions WHERE ended_at IS NOT NULL " +
                ") t GROUP BY day ORDER BY day DESC LIMIT ?";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(days)});
        List<LabelValue> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(new LabelValue(c.getString(0), c.getInt(1)));
        }
        c.close();
        java.util.Collections.reverse(list);
        return list;
    }

    // Tỉ lệ đúng trung bình (toàn hệ thống) tính theo user_stats_total
    public double getAverageAccuracyPercent() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(correct_answers), SUM(total_questions) FROM user_stats_total";
        Cursor c = db.rawQuery(sql, null);
        double percent = 0.0;
        if (c.moveToFirst()) {
            int sumCorrect = c.isNull(0) ? 0 : c.getInt(0);
            int sumTotal = c.isNull(1) ? 0 : c.getInt(1);
            if (sumTotal > 0) percent = (sumCorrect * 100.0) / sumTotal;
        }
        c.close();
        return percent;
    }

    // Lượt chơi hôm nay (số session kết thúc trong ngày hiện tại)
    public int getGamesPlayedToday() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM user_sessions WHERE ended_at IS NOT NULL " +
                "AND strftime('%Y-%m-%d', ended_at/1000, 'unixepoch') = strftime('%Y-%m-%d', 'now', 'localtime')";
        Cursor c = db.rawQuery(sql, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
}


