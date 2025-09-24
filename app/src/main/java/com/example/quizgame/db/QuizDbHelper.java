package com.example.quizgame.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class QuizDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "quiz_game.db";
	public static final int DB_VERSION = 3;

    public QuizDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Bật ràng buộc khóa ngoại
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo các bảng
		db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
				"id INTEGER PRIMARY KEY AUTOINCREMENT," +
				"username TEXT NOT NULL UNIQUE," +
				"password_hash TEXT NOT NULL," +
				"email TEXT," +
				"role TEXT NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN'))," +
				"created_at INTEGER NOT NULL" +
				");");

		// Unique email nếu có giá trị (cho phép NULL) để tránh xung đột
		db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS uniq_users_email_not_null ON users(email) WHERE email IS NOT NULL;");

        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL UNIQUE," +
                "slug TEXT NOT NULL UNIQUE" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS questions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "content TEXT NOT NULL," +
                "level TEXT NOT NULL DEFAULT 'easy' CHECK (level IN ('easy','hard'))," +
                "time_limit_seconds INTEGER NOT NULL DEFAULT 5," +
                "is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0,1))," +
                "created_at INTEGER NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS answers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "question_id INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "is_correct INTEGER NOT NULL DEFAULT 0 CHECK (is_correct IN (0,1))," +
                "FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE" +
                ");");

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS one_correct_answer_per_question " +
                "ON answers (question_id) WHERE is_correct = 1;");

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS uniq_answer_text_per_question " +
                "ON answers (question_id, content);");

        db.execSQL("CREATE TABLE IF NOT EXISTS question_categories (" +
                "question_id INTEGER NOT NULL," +
                "category_id INTEGER NOT NULL," +
                "PRIMARY KEY (question_id, category_id)," +
                "FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE," +
                "FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE" +
                ");");

        db.execSQL("CREATE TABLE IF NOT EXISTS user_sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "started_at INTEGER NOT NULL," +
                "ended_at INTEGER," +
                "total_questions INTEGER NOT NULL DEFAULT 0," +
                "correct_count INTEGER NOT NULL DEFAULT 0," +
                "score INTEGER NOT NULL DEFAULT 0," +
                "mode TEXT," +
                "CHECK (total_questions >= 0 AND correct_count >= 0 AND score >= 0)," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ");");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_user_sessions_user ON user_sessions(user_id);");

        db.execSQL("CREATE TABLE IF NOT EXISTS session_answers (" +
                "id TEXT PRIMARY KEY," +
                "session_id INTEGER NOT NULL," +
                "question_id INTEGER NOT NULL," +
                "answer_id INTEGER," +
                "is_correct INTEGER NOT NULL CHECK (is_correct IN (0,1))," +
                "response_ms INTEGER," +
                "answered_at INTEGER NOT NULL," +
                "UNIQUE (session_id, question_id)," +
                "FOREIGN KEY (session_id) REFERENCES user_sessions(id) ON DELETE CASCADE," +
                "FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE RESTRICT," +
                "FOREIGN KEY (answer_id) REFERENCES answers(id) ON DELETE RESTRICT" +
                ");");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_session_answers_session ON session_answers(session_id);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_session_answers_question ON session_answers(question_id);");

		db.execSQL("CREATE TABLE IF NOT EXISTS user_stats_daily (" +
                "user_id TEXT NOT NULL," +
                "day TEXT NOT NULL," +
                "questions_answered INTEGER NOT NULL DEFAULT 0," +
                "correct_answers INTEGER NOT NULL DEFAULT 0," +
                "avg_response_ms INTEGER," +
                "PRIMARY KEY (user_id, day)," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ");");

		// Bảng quản lý phiên đăng nhập
		db.execSQL("CREATE TABLE IF NOT EXISTS login_sessions (" +
				"id INTEGER PRIMARY KEY AUTOINCREMENT," +
				"user_id INTEGER NOT NULL," +
				"token TEXT NOT NULL UNIQUE," +
				"created_at INTEGER NOT NULL," +
				"expires_at INTEGER," +
				"last_seen_at INTEGER," +
				"device_info TEXT," +
				"ip TEXT," +
				"revoked INTEGER NOT NULL DEFAULT 0 CHECK (revoked IN (0,1))," +
				"FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
				");");
		db.execSQL("CREATE INDEX IF NOT EXISTS idx_login_sessions_user ON login_sessions(user_id);");

		// Bảng tổng hợp để xếp hạng nhanh
		db.execSQL("CREATE TABLE IF NOT EXISTS user_stats_total (" +
				"user_id TEXT PRIMARY KEY," +
				"total_questions INTEGER NOT NULL DEFAULT 0," +
				"correct_answers INTEGER NOT NULL DEFAULT 0," +
				"total_score INTEGER NOT NULL DEFAULT 0," +
				"last_active INTEGER," +
				"FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
				");");
        // Thêm dữ liệu mặc định khi tạo DB lần đầu
        QuizDbSeeder.seed(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Nếu DB đã tồn tại, kiểm tra nếu rỗng thì mới seed dữ liệu mặc định
        if (QuizDbSeeder.isDbEmpty(db)) {
            QuizDbSeeder.seed(db);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Thêm cột email, role cho users (idempotent nếu đã có)
            db.execSQL("ALTER TABLE users ADD COLUMN email TEXT");
            db.execSQL("ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN'))");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS uniq_users_email_not_null ON users(email) WHERE email IS NOT NULL;");

            // Tạo bảng login_sessions
            db.execSQL("CREATE TABLE IF NOT EXISTS login_sessions (" +
                    "id TEXT PRIMARY KEY," +
                    "user_id TEXT NOT NULL," +
                    "token TEXT NOT NULL UNIQUE," +
                    "created_at INTEGER NOT NULL," +
                    "expires_at INTEGER," +
                    "last_seen_at INTEGER," +
                    "device_info TEXT," +
                    "ip TEXT," +
                    "revoked INTEGER NOT NULL DEFAULT 0 CHECK (revoked IN (0,1))," +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_login_sessions_user ON login_sessions(user_id);");

            // Tạo bảng user_stats_total
            db.execSQL("CREATE TABLE IF NOT EXISTS user_stats_total (" +
                    "user_id TEXT PRIMARY KEY," +
                    "total_questions INTEGER NOT NULL DEFAULT 0," +
                    "correct_answers INTEGER NOT NULL DEFAULT 0," +
                    "total_score INTEGER NOT NULL DEFAULT 0," +
                    "last_active INTEGER," +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");");
        }
    }
}
