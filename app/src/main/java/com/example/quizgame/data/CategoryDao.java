package com.example.quizgame.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.quizgame.db.QuizDbHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CategoryDao {
    private final QuizDbHelper dbHelper;

    public CategoryDao(Context context) {
        dbHelper = new QuizDbHelper(context);
    }

    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery("SELECT id, name FROM categories ORDER BY name ASC", null);
        while (cursor.moveToNext()) {
            categories.add(new Category(cursor.getInt(0), cursor.getString(1)));
        }
        cursor.close();
        return categories;
    }

    public List<Category> getCategoriesWithPagination(int limit, int offset) {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name FROM categories ORDER BY name ASC LIMIT ? OFFSET ?";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(limit), String.valueOf(offset)});
        while (cursor.moveToNext()) {
            categories.add(new Category(cursor.getInt(0), cursor.getString(1)));
        }
        cursor.close();
        return categories;
    }

    public List<Category> searchCategories(String query) {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name FROM categories WHERE LOWER(name) LIKE LOWER(?) ORDER BY name ASC";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(sql, new String[]{"%" + query + "%"});
        while (cursor.moveToNext()) {
            categories.add(new Category(cursor.getInt(0), cursor.getString(1)));
        }
        cursor.close();
        return categories;
    }

    public int getTotalCategories() {
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM categories", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getQuestionCountByCategory(int categoryId) {
        String sql = "SELECT COUNT(*) FROM question_categories WHERE category_id = ?";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(categoryId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public boolean addCategory(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        
        // Check if category already exists
        if (isCategoryExists(name)) return false;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        // Don't put id - let AUTOINCREMENT handle it
        values.put("name", name.trim());
        // Generate slug from name
        values.put("slug", generateSlug(name.trim()));
        
        long result = db.insert("categories", null, values);
        return result != -1;
    }

    public boolean updateCategory(int categoryId, String newName) {
        if (newName == null || newName.trim().isEmpty()) return false;
        
        // Check if new name already exists (excluding current category)
        if (isCategoryExists(newName, String.valueOf(categoryId))) return false;
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", newName.trim());
        values.put("slug", generateSlug(newName.trim()));
        
        int result = db.update("categories", values, "id = ?", new String[]{String.valueOf(categoryId)});
        return result > 0;
    }

    public boolean deleteCategory(int categoryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // First, delete all question-category relationships
        db.delete("question_categories", "category_id = ?", new String[]{String.valueOf(categoryId)});
        
        // Then delete the category
        int result = db.delete("categories", "id = ?", new String[]{String.valueOf(categoryId)});
        return result > 0;
    }

    public boolean isCategoryExists(String name) {
        return isCategoryExists(name, null);
    }

    public boolean isCategoryExists(String name, String excludeId) {
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)";
        String[] args = {name.trim()};
        
        if (excludeId != null) {
            sql += " AND id != ?";
            args = new String[]{name.trim(), excludeId};
        }
        
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(sql, args);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count > 0;
    }

    public Category getCategoryById(int categoryId) {
        String sql = "SELECT id, name FROM categories WHERE id = ?";
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(categoryId)});
        Category category = null;
        if (cursor.moveToFirst()) {
            category = new Category(cursor.getInt(0), cursor.getString(1));
        }
        cursor.close();
        return category;
    }
    
    private String generateSlug(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        
        return name.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "") // Remove special characters
                .replaceAll("\\s+", "-") // Replace spaces with hyphens
                .replaceAll("-+", "-") // Replace multiple hyphens with single
                .replaceAll("^-|-$", ""); // Remove leading/trailing hyphens
    }

    public static class Category {
        public int id;
        public String name;
        public Category(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }
}

