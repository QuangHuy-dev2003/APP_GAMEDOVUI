package com.example.quizgame.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.quizgame.db.QuizDbHelper;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthDAO {
    private final QuizDbHelper dbHelper;

    public AuthDAO(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    // Kiểm tra username đã tồn tại chưa
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"id"}, "username=?", new String[]{username}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Kiểm tra email đã tồn tại chưa
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"id"}, "email=?", new String[]{email}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Đăng ký user mới kèm email, mặc định role USER
    public boolean registerUser(String username, String email, String password) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || password == null || password.length() < 4) return false;
        if (isUsernameExists(username)) return false;
        if (isEmailExists(email)) return false;
        String passwordHash = hashPassword(password);
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("email", email);
        values.put("password_hash", passwordHash);
        values.put("role", "USER");
        values.put("created_at", System.currentTimeMillis());
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long result = db.insert("users", null, values);
        return result != -1;
    }

    // Đăng nhập theo email + password, trả về userId nếu đúng, null nếu sai
    public String loginByEmail(String email, String password) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String passwordHash = hashPassword(password);
        Cursor cursor = db.query("users", new String[]{"id"}, "email=? AND password_hash=?", new String[]{email, passwordHash}, null, null, null);
        String userId = null;
        if (cursor.moveToFirst()) {
            userId = cursor.getString(cursor.getColumnIndexOrThrow("id"));
        }
        cursor.close();
        return userId;
    }

    // Hỗ trợ: lấy email theo id (nếu cần hiển thị)
    public String getEmailById(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query("users", new String[]{"email"}, "id=?", new String[]{userId}, null, null, null);
        String email = null;
        if (c.moveToFirst()) email = c.getString(0);
        c.close();
        return email;
    }

    // Hỗ trợ: lấy username theo id
    public String getUsernameById(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query("users", new String[]{"username"}, "id=?", new String[]{userId}, null, null, null);
        String username = null;
        if (c.moveToFirst()) username = c.getString(0);
        c.close();
        return username;
    }

    // Hỗ trợ: lấy role theo id
    public String getUserRoleById(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query("users", new String[]{"role"}, "id=?", new String[]{userId}, null, null, null);
        String role = null;
        if (c.moveToFirst()) role = c.getString(0);
        c.close();
        return role;
    }

    // Đếm tổng số user
    public int getTotalUsers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM users", null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    // Hash nhẹ bằng SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // fallback nếu lỗi
        }
    }
}
