package com.example.quizgame.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quizgame.db.QuizDbHelper;
import com.example.quizgame.ui.RankAdapter;
import java.util.ArrayList;
import java.util.List;

public class RankDao {
    private final QuizDbHelper dbHelper;

    public RankDao(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    /**
     * Lấy danh sách xếp hạng với phân trang
     * @param limit Số lượng bản ghi tối đa
     * @param offset Vị trí bắt đầu
     * @return Danh sách RankItem
     */
    public List<RankAdapter.RankItem> getRankingList(int limit, int offset) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT " +
                "ust.user_id, " +
                "u.username, " +
                "ust.total_score, " +
                "ust.total_questions, " +
                "ust.correct_answers, " +
                "ust.last_active, " +
                "ROW_NUMBER() OVER (ORDER BY ust.total_score DESC, ust.correct_answers DESC, ust.last_active DESC) as rank_num " +
                "FROM user_stats_total ust " +
                "JOIN users u ON u.id = ust.user_id " +
                "WHERE ust.total_score > 0 " +
                "ORDER BY ust.total_score DESC, ust.correct_answers DESC, ust.last_active DESC " +
                "LIMIT ? OFFSET ?";
        
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(limit), String.valueOf(offset)});
        
        List<RankAdapter.RankItem> rankItems = new ArrayList<>();
        int currentRank = offset + 1;
        
        while (cursor.moveToNext()) {
            String userId = cursor.getString(0);
            String username = cursor.getString(1);
            int totalScore = cursor.getInt(2);
            int totalQuestions = cursor.getInt(3);
            int correctAnswers = cursor.getInt(4);
            long lastActive = cursor.getLong(5);
            
            RankAdapter.RankItem item = new RankAdapter.RankItem(
                currentRank, username, totalScore, totalQuestions, correctAnswers, lastActive
            );
            rankItems.add(item);
            currentRank++;
        }
        
        cursor.close();
        return rankItems;
    }

    /**
     * Lấy tổng số người dùng có điểm số
     * @return Số lượng người dùng
     */
    public int getTotalUsersWithScore() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT COUNT(*) FROM user_stats_total WHERE total_score > 0";
        Cursor cursor = db.rawQuery(sql, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        return count;
    }

    /**
     * Lấy thông tin xếp hạng của một user cụ thể
     * @param userId ID của user
     * @return RankItem của user hoặc null nếu không tìm thấy
     */
    public RankAdapter.RankItem getUserRank(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT " +
                "ust.user_id, " +
                "u.username, " +
                "ust.total_score, " +
                "ust.total_questions, " +
                "ust.correct_answers, " +
                "ust.last_active, " +
                "(SELECT COUNT(*) + 1 FROM user_stats_total ust2 " +
                " WHERE ust2.total_score > ust.total_score " +
                " OR (ust2.total_score = ust.total_score AND ust2.correct_answers > ust.correct_answers) " +
                " OR (ust2.total_score = ust.total_score AND ust2.correct_answers = ust.correct_answers AND ust2.last_active > ust.last_active)) as rank_num " +
                "FROM user_stats_total ust " +
                "JOIN users u ON u.id = ust.user_id " +
                "WHERE ust.user_id = ? AND ust.total_score > 0";
        
        Cursor cursor = db.rawQuery(sql, new String[]{userId});
        
        RankAdapter.RankItem item = null;
        if (cursor.moveToFirst()) {
            String username = cursor.getString(1);
            int totalScore = cursor.getInt(2);
            int totalQuestions = cursor.getInt(3);
            int correctAnswers = cursor.getInt(4);
            long lastActive = cursor.getLong(5);
            int rank = cursor.getInt(6);
            
            item = new RankAdapter.RankItem(
                rank, username, totalScore, totalQuestions, correctAnswers, lastActive
            );
        }
        
        cursor.close();
        return item;
    }

    /**
     * Lấy top 3 người chơi xuất sắc nhất
     * @return Danh sách top 3
     */
    public List<RankAdapter.RankItem> getTopThree() {
        return getRankingList(3, 0);
    }

    /**
     * Lấy thống kê tổng quan về xếp hạng
     * @return Object chứa thống kê
     */
    public RankingStats getRankingStats() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT " +
                "COUNT(*) as total_users, " +
                "AVG(total_score) as avg_score, " +
                "MAX(total_score) as max_score, " +
                "MIN(total_score) as min_score " +
                "FROM user_stats_total " +
                "WHERE total_score > 0";
        
        Cursor cursor = db.rawQuery(sql, null);
        
        RankingStats stats = null;
        if (cursor.moveToFirst()) {
            int totalUsers = cursor.getInt(0);
            double avgScore = cursor.getDouble(1);
            int maxScore = cursor.getInt(2);
            int minScore = cursor.getInt(3);
            
            stats = new RankingStats(totalUsers, avgScore, maxScore, minScore);
        }
        
        cursor.close();
        return stats;
    }

    /**
     * Lấy tổng điểm của user
     * @param userId ID của user
     * @return Tổng điểm
     */
    public int getTotalScoreByUserId(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT total_score FROM user_stats_total WHERE user_id = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{userId});
        
        int totalScore = 0;
        if (cursor.moveToFirst()) {
            totalScore = cursor.getInt(0);
        }
        
        cursor.close();
        return totalScore;
    }

    /**
     * Lấy số lượt chơi của user
     * @param userId ID của user
     * @return Số lượt chơi
     */
    public int getGamesPlayedByUserId(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT COUNT(*) FROM user_sessions WHERE user_id = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{userId});
        
        int gamesPlayed = 0;
        if (cursor.moveToFirst()) {
            gamesPlayed = cursor.getInt(0);
        }
        
        cursor.close();
        return gamesPlayed;
    }

    /**
     * Lấy độ chính xác của user
     * @param userId ID của user
     * @return Độ chính xác (0-100)
     */
    public float getAccuracyByUserId(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String sql = "SELECT total_questions, correct_answers FROM user_stats_total WHERE user_id = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{userId});
        
        float accuracy = 0f;
        if (cursor.moveToFirst()) {
            int totalQuestions = cursor.getInt(0);
            int correctAnswers = cursor.getInt(1);
            
            if (totalQuestions > 0) {
                accuracy = (float) correctAnswers / totalQuestions * 100;
            }
        }
        
        cursor.close();
        return accuracy;
    }

    /**
     * Cập nhật thống kê tổng hợp cho user sau khi chơi game
     * @param userId ID của user
     * @param questionsAnswered Số câu hỏi đã trả lời
     * @param correctAnswers Số câu trả lời đúng
     * @param score Điểm số đạt được
     */
    public void updateUserStats(String userId, int questionsAnswered, int correctAnswers, int score) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Kiểm tra xem user đã có stats chưa
        String checkSql = "SELECT COUNT(*) FROM user_stats_total WHERE user_id = ?";
        Cursor checkCursor = db.rawQuery(checkSql, new String[]{userId});
        boolean userExists = false;
        if (checkCursor.moveToFirst()) {
            userExists = checkCursor.getInt(0) > 0;
        }
        checkCursor.close();
        
        if (userExists) {
            // Cập nhật stats hiện có
            String updateSql = "UPDATE user_stats_total SET " +
                "total_questions = total_questions + ?, " +
                "correct_answers = correct_answers + ?, " +
                "total_score = total_score + ?, " +
                "last_active = ? " +
                "WHERE user_id = ?";
            db.execSQL(updateSql, new Object[]{questionsAnswered, correctAnswers, score, 
                System.currentTimeMillis(), userId});
        } else {
            // Tạo stats mới
            String insertSql = "INSERT INTO user_stats_total (user_id, total_questions, correct_answers, total_score, last_active) " +
                "VALUES (?, ?, ?, ?, ?)";
            db.execSQL(insertSql, new Object[]{userId, questionsAnswered, correctAnswers, score, 
                System.currentTimeMillis()});
        }
    }

    /**
     * Class chứa thống kê tổng quan về xếp hạng
     */
    public static class RankingStats {
        public final int totalUsers;
        public final double averageScore;
        public final int maxScore;
        public final int minScore;

        public RankingStats(int totalUsers, double averageScore, int maxScore, int minScore) {
            this.totalUsers = totalUsers;
            this.averageScore = averageScore;
            this.maxScore = maxScore;
            this.minScore = minScore;
        }
    }
}
