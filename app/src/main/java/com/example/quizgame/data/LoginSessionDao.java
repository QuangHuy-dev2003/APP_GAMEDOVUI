package com.example.quizgame.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quizgame.db.QuizDbHelper;

import java.util.UUID;

public class LoginSessionDao {
    private final QuizDbHelper dbHelper;

    public LoginSessionDao(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    // Tạo phiên đăng nhập mới, trả về token
    public String createSession(String userId, long ttlMillis) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String token = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();
        Long expiresAt = (ttlMillis > 0) ? (now + ttlMillis) : null;

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("token", token);
        values.put("created_at", now);
        if (expiresAt != null) values.put("expires_at", expiresAt);
        values.put("last_seen_at", now);
        values.put("revoked", 0);
        db.insert("login_sessions", null, values);
        return token;
    }

    // Cập nhật last_seen nếu token còn hiệu lực
    public boolean touch(String token) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long now = System.currentTimeMillis();
        Cursor c = db.rawQuery(
                "SELECT user_id FROM login_sessions WHERE token=? AND revoked=0 AND (expires_at IS NULL OR expires_at > ?)",
                new String[]{token, String.valueOf(now)}
        );
        boolean valid = c.moveToFirst();
        c.close();
        if (!valid) return false;
        ContentValues v = new ContentValues();
        v.put("last_seen_at", now);
        db.update("login_sessions", v, "token=?", new String[]{token});
        return true;
    }

    // Lấy userId từ token hợp lệ
    public String getUserIdByToken(String token) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        long now = System.currentTimeMillis();
        Cursor c = db.rawQuery(
                "SELECT user_id FROM login_sessions WHERE token=? AND revoked=0 AND (expires_at IS NULL OR expires_at > ?)",
                new String[]{token, String.valueOf(now)}
        );
        String userId = null;
        if (c.moveToFirst()) userId = c.getString(0);
        c.close();
        return userId;
    }

    // Thu hồi token
    public void revoke(String token) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("revoked", 1);
        db.update("login_sessions", v, "token=?", new String[]{token});
    }
}


