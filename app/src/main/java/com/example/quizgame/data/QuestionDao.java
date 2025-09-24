package com.example.quizgame.data;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quizgame.db.QuizDbHelper;
import com.example.quizgame.model.AnswerOption;
import com.example.quizgame.model.QuestionWithAnswers;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionDao {
    private final QuizDbHelper dbHelper;

    public QuestionDao(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    /**
     * Lấy danh sách câu hỏi theo categoryId và level, mỗi lần lấy tối đa 10 câu, đảo thứ tự ngẫu nhiên.
     */
    public List<QuestionWithAnswers> getQuestions(String categoryId, String level, int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<QuestionWithAnswers> questions = new ArrayList<>();
        String sql = "SELECT q.id, q.content, q.level, q.time_limit_seconds " +
                "FROM questions q " +
                "JOIN question_categories qc ON q.id = qc.question_id " +
                "WHERE qc.category_id = ? AND q.level = ? AND q.is_active = 1 " +
                "ORDER BY RANDOM() LIMIT ?";
        Cursor cursor = db.rawQuery(sql, new String[]{categoryId, level, String.valueOf(limit)});
        while (cursor.moveToNext()) {
            String qid = String.valueOf(cursor.getInt(0));
            String content = cursor.getString(1);
            String qlevel = cursor.getString(2);
            int timeLimit = cursor.getInt(3);
            List<String> categories = getCategoriesForQuestion(db, qid);
            List<AnswerOption> options = getAnswerOptions(db, qid);
            questions.add(new QuestionWithAnswers(qid, content, qlevel, timeLimit, categories, options));
        }
        cursor.close();
        // Đảo thứ tự câu hỏi thêm lần nữa cho chắc
        Collections.shuffle(questions);
        return questions;
    }

    /**
     * Lấy danh sách câu hỏi phục vụ màn quản trị (không lọc), giới hạn số lượng.
     */
    public List<QuestionWithAnswers> getAllQuestions(int limit) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<QuestionWithAnswers> questions = new ArrayList<>();
        String sql = "SELECT q.id, q.content, q.level, q.time_limit_seconds " +
                "FROM questions q " +
                "WHERE q.is_active = 1 " +
                "ORDER BY q.id DESC " +
                "LIMIT ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(limit)});
        while (cursor.moveToNext()) {
            String qid = String.valueOf(cursor.getInt(0));
            String content = cursor.getString(1);
            String qlevel = cursor.getString(2);
            int timeLimit = cursor.getInt(3);
            List<String> categories = getCategoriesForQuestion(db, qid);
            List<AnswerOption> options = getAnswerOptions(db, qid);
            questions.add(new QuestionWithAnswers(qid, content, qlevel, timeLimit, categories, options));
        }
        cursor.close();
        return questions;
    }

    /**
     * Đếm tất cả câu hỏi đang active
     */
    public int countAllQuestions() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM questions WHERE is_active = 1", null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    /**
     * Đếm tổng số câu hỏi theo filter (search LIKE theo nội dung, lọc theo category name, level)
     */
    public int countQuestions(String categoryNameOrNull, String levelOrNull, String searchQueryOrNull) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT q.id) FROM questions q ");
        List<String> args = new ArrayList<>();
        if (categoryNameOrNull != null) {
            sql.append("JOIN question_categories qc ON q.id = qc.question_id ");
            sql.append("JOIN categories c ON c.id = qc.category_id ");
        }
        sql.append("WHERE q.is_active = 1 ");
        if (levelOrNull != null) {
            sql.append("AND q.level = ? ");
            args.add(levelOrNull);
        }
        if (categoryNameOrNull != null) {
            sql.append("AND c.name = ? ");
            args.add(categoryNameOrNull);
        }
        if (searchQueryOrNull != null && !searchQueryOrNull.isEmpty()) {
            sql.append("AND q.content LIKE ? ");
            args.add("%" + searchQueryOrNull + "%");
        }
        Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    /**
     * Lấy danh sách câu hỏi theo filter + phân trang OFFSET
     */
    public List<QuestionWithAnswers> findQuestions(String categoryNameOrNull, String levelOrNull, String searchQueryOrNull, int limit, int offset) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder sql = new StringBuilder();
        List<String> args = new ArrayList<>();
        sql.append("SELECT DISTINCT q.id, q.content, q.level, q.time_limit_seconds FROM questions q ");
        if (categoryNameOrNull != null) {
            sql.append("JOIN question_categories qc ON q.id = qc.question_id ");
            sql.append("JOIN categories c ON c.id = qc.category_id ");
        }
        sql.append("WHERE q.is_active = 1 ");
        if (levelOrNull != null) {
            sql.append("AND q.level = ? ");
            args.add(levelOrNull);
        }
        if (categoryNameOrNull != null) {
            sql.append("AND c.name = ? ");
            args.add(categoryNameOrNull);
        }
        if (searchQueryOrNull != null && !searchQueryOrNull.isEmpty()) {
            sql.append("AND q.content LIKE ? ");
            args.add("%" + searchQueryOrNull + "%");
        }
        sql.append("ORDER BY q.id DESC LIMIT ? OFFSET ?");
        args.add(String.valueOf(limit));
        args.add(String.valueOf(offset));

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        List<QuestionWithAnswers> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            String qid = String.valueOf(cursor.getInt(0));
            String content = cursor.getString(1);
            String qlevel = cursor.getString(2);
            int timeLimit = cursor.getInt(3);
            List<String> categories = getCategoriesForQuestion(db, qid);
            List<AnswerOption> options = getAnswerOptions(db, qid);
            list.add(new QuestionWithAnswers(qid, content, qlevel, timeLimit, categories, options));
        }
        cursor.close();
        return list;
    }

    /**
     * Thêm mới câu hỏi + 4 đáp án + gán chủ đề
     */
    public boolean addQuestion(String content, String levelEn, int timeLimitSeconds, List<Integer> categoryIds, List<AnswerOption> options) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues qv = new ContentValues();
            qv.put("content", content);
            // DB CHECK constraint requires lowercase values ('easy','hard')
            qv.put("level", levelEn == null ? null : levelEn.toLowerCase());
            qv.put("time_limit_seconds", timeLimitSeconds);
            qv.put("is_active", 1);
            // theo schema: questions.created_at INTEGER NOT NULL
            qv.put("created_at", System.currentTimeMillis());
            long qid = db.insertOrThrow("questions", null, qv);

            // answers
            for (AnswerOption op : options) {
                ContentValues av = new ContentValues();
                av.put("question_id", qid);
                av.put("content", op.content);
                av.put("is_correct", op.isCorrect ? 1 : 0);
                db.insertOrThrow("answers", null, av);
            }

            // categories link
            for (Integer cid : categoryIds) {
                ContentValues cv = new ContentValues();
                cv.put("question_id", qid);
                cv.put("category_id", cid);
                db.insertOrThrow("question_categories", null, cv);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            android.util.Log.e("QuestionDao", "addQuestion failed: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Cập nhật câu hỏi: nội dung, level, danh mục liên kết và 4 đáp án
     */
    public boolean updateQuestion(String questionId, String content, String levelEn, int timeLimitSeconds, List<Integer> categoryIds, List<AnswerOption> options) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            // update question
            ContentValues qv = new ContentValues();
            qv.put("content", content);
            qv.put("level", levelEn == null ? null : levelEn.toLowerCase());
            qv.put("time_limit_seconds", timeLimitSeconds);
            db.update("questions", qv, "id = ?", new String[]{questionId});

            // replace answers
            db.delete("answers", "question_id = ?", new String[]{questionId});
            for (AnswerOption op : options) {
                ContentValues av = new ContentValues();
                av.put("question_id", questionId);
                av.put("content", op.content);
                av.put("is_correct", op.isCorrect ? 1 : 0);
                db.insertOrThrow("answers", null, av);
            }

            // replace category links
            db.delete("question_categories", "question_id = ?", new String[]{questionId});
            for (Integer cid : categoryIds) {
                ContentValues cv = new ContentValues();
                cv.put("question_id", questionId);
                cv.put("category_id", cid);
                db.insertOrThrow("question_categories", null, cv);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            android.util.Log.e("QuestionDao", "updateQuestion failed: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Xóa câu hỏi cùng các liên kết
     */
    public boolean deleteQuestion(String questionId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("answers", "question_id = ?", new String[]{questionId});
            db.delete("question_categories", "question_id = ?", new String[]{questionId});
            db.delete("questions", "id = ?", new String[]{questionId});
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            android.util.Log.e("QuestionDao", "deleteQuestion failed: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private List<String> getCategoriesForQuestion(SQLiteDatabase db, String questionId) {
        List<String> cats = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT c.name FROM categories c JOIN question_categories qc ON c.id = qc.category_id WHERE qc.question_id = ?", new String[]{questionId});
        while (c.moveToNext()) cats.add(c.getString(0));
        c.close();
        return cats;
    }

    private List<AnswerOption> getAnswerOptions(SQLiteDatabase db, String questionId) {
        List<AnswerOption> options = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT id, content, is_correct FROM answers WHERE question_id = ?", new String[]{questionId});
        while (c.moveToNext()) {
            String id = String.valueOf(c.getInt(0));
            String content = c.getString(1);
            boolean isCorrect = c.getInt(2) == 1;
            options.add(new AnswerOption(id, content, isCorrect));
        }
        c.close();
        // Đảo thứ tự đáp án
        Collections.shuffle(options);
        return options;
    }
}

