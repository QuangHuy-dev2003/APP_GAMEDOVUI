package com.example.quizgame.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class QuizDbSeeder {
    public static void seed(SQLiteDatabase db) {
        seedAdmin(db);
        seedCategories(db);
        seedQuestionsAndAnswers(db);
    }

    private static void seedAdmin(SQLiteDatabase db) {
        // Kiểm tra đã có user ADMIN chưa theo username hoặc email
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE username = ? OR email = ? LIMIT 1", new String[]{"ADMIN", "admin@gmail.com"});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        if (exists) return;

        ContentValues values = new ContentValues();
        values.put("username", "ADMIN");
        values.put("password_hash", sha256("admin123"));
        values.put("email", "admin@gmail.com");
        values.put("role", "ADMIN");
        values.put("created_at", System.currentTimeMillis());
        db.insert("users", null, values);
    }

    private static String sha256(String text) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            return text;
        }
    }

    private static void seedCategories(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM categories", null);
        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
            insertCategory(db, "Địa Lý", "dia-ly");
            insertCategory(db, "Lịch Sử", "lich-su");
            insertCategory(db, "Đời Sống", "doi-song");
        }
        cursor.close();
    }

    private static void insertCategory(SQLiteDatabase db, String name, String slug) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("slug", slug);
        db.insert("categories", null, values);
    }

    private static void seedQuestionsAndAnswers(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM questions", null);
        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
            seedDiaLy(db);
            seedLichSu(db);
            seedDoiSong(db);
        }
        cursor.close();
    }

    // Mỗi hàm seedX sẽ thêm 10 câu hỏi và đáp án cho từng thể loại
    private static void seedDiaLy(SQLiteDatabase db) {
        String categoryId = getCategoryId(db, "Địa Lý");
        // Câu hỏi 1
        String q1 = insertQuestion(db, "Thủ đô của Việt Nam là gì?", "easy", 6);
        insertAnswer(db, q1, "Hà Nội", true);
        insertAnswer(db, q1, "TP. Hồ Chí Minh", false);
        insertAnswer(db, q1, "Đà Nẵng", false);
        insertAnswer(db, q1, "Hải Phòng", false);
        linkQuestionCategory(db, q1, categoryId);
        // Câu hỏi 2
        String q2 = insertQuestion(db, "Sông dài nhất Việt Nam là?", "easy", 6);
        insertAnswer(db, q2, "Sông Mekong", true);
        insertAnswer(db, q2, "Sông Hồng", false);
        insertAnswer(db, q2, "Sông Đà", false);
        insertAnswer(db, q2, "Sông Đồng Nai", false);
        linkQuestionCategory(db, q2, categoryId);
        String q3 = insertQuestion(db, "Biển nào nằm ở phía Đông Việt Nam?", "easy", 6);
        insertAnswer(db, q3, "Biển Đông", true);
        insertAnswer(db, q3, "Biển Andaman", false);
        insertAnswer(db, q3, "Biển Java", false);
        insertAnswer(db, q3, "Biển Bắc", false);
        linkQuestionCategory(db, q3, categoryId);

        String q4 = insertQuestion(db, "Thủ đô của Lào là gì?", "easy", 6);
        insertAnswer(db, q4, "Viêng Chăn (Vientiane)", true);
        insertAnswer(db, q4, "Luang Prabang", false);
        insertAnswer(db, q4, "Savannakhet", false);
        insertAnswer(db, q4, "Pakse", false);
        linkQuestionCategory(db, q4, categoryId);

        String q5 = insertQuestion(db, "Thành phố trung tâm vùng Tây Nam Bộ là?", "easy", 6);
        insertAnswer(db, q5, "Cần Thơ", true);
        insertAnswer(db, q5, "Mỹ Tho", false);
        insertAnswer(db, q5, "Rạch Giá", false);
        insertAnswer(db, q5, "Long Xuyên", false);
        linkQuestionCategory(db, q5, categoryId);

        String q6 = insertQuestion(db, "Con sông chảy qua Hà Nội là?", "easy", 6);
        insertAnswer(db, q6, "Sông Hồng", true);
        insertAnswer(db, q6, "Sông Đà", false);
        insertAnswer(db, q6, "Sông Thu Bồn", false);
        insertAnswer(db, q6, "Sông Lô", false);
        linkQuestionCategory(db, q6, categoryId);

        String q7 = insertQuestion(db, "Đảo lớn nhất Việt Nam là?", "easy", 6);
        insertAnswer(db, q7, "Phú Quốc", true);
        insertAnswer(db, q7, "Cát Bà", false);
        insertAnswer(db, q7, "Lý Sơn", false);
        insertAnswer(db, q7, "Côn Sơn", false);
        linkQuestionCategory(db, q7, categoryId);

        String q8 = insertQuestion(db, "Vịnh nổi tiếng thuộc tỉnh Quảng Ninh, Di sản UNESCO là?", "easy", 6);
        insertAnswer(db, q8, "Vịnh Hạ Long", true);
        insertAnswer(db, q8, "Vịnh Nha Trang", false);
        insertAnswer(db, q8, "Vịnh Cam Ranh", false);
        insertAnswer(db, q8, "Vịnh Lan Hạ", false);
        linkQuestionCategory(db, q8, categoryId);

        String q9 = insertQuestion(db, "Dãy núi cao nhất Việt Nam là?", "easy", 6);
        insertAnswer(db, q9, "Hoàng Liên Sơn", true);
        insertAnswer(db, q9, "Bạch Mã", false);
        insertAnswer(db, q9, "Đông Triều", false);
        insertAnswer(db, q9, "Trường Sơn Bắc", false);
        linkQuestionCategory(db, q9, categoryId);

        String q10 = insertQuestion(db, "Thủ đô của Thái Lan là?", "easy", 6);
        insertAnswer(db, q10, "Bangkok", true);
        insertAnswer(db, q10, "Chiang Mai", false);
        insertAnswer(db, q10, "Phuket", false);
        insertAnswer(db, q10, "Pattaya", false);
        linkQuestionCategory(db, q10, categoryId);

// ===== HARD (10 câu) =====
        String h1 = insertQuestion(db, "Điểm cực Đông trên đất liền Việt Nam (Mũi Đôi) thuộc tỉnh nào?", "hard", 8);
        insertAnswer(db, h1, "Khánh Hòa", true);
        insertAnswer(db, h1, "Phú Yên", false);
        insertAnswer(db, h1, "Ninh Thuận", false);
        insertAnswer(db, h1, "Bình Định", false);
        linkQuestionCategory(db, h1, categoryId);

        String h2 = insertQuestion(db, "Tỉnh có diện tích lớn nhất Việt Nam là?", "hard", 8);
        insertAnswer(db, h2, "Nghệ An", true);
        insertAnswer(db, h2, "Gia Lai", false);
        insertAnswer(db, h2, "Sơn La", false);
        insertAnswer(db, h2, "Đắk Lắk", false);
        linkQuestionCategory(db, h2, categoryId);

        String h3 = insertQuestion(db, "Đỉnh Fansipan cao khoảng bao nhiêu mét?", "hard", 8);
        insertAnswer(db, h3, "3.143 m", true);
        insertAnswer(db, h3, "3.314 m", false);
        insertAnswer(db, h3, "2.998 m", false);
        insertAnswer(db, h3, "3.243 m", false);
        linkQuestionCategory(db, h3, categoryId);

        String h4 = insertQuestion(db, "Con sông dài nhất chảy hoàn toàn trong lãnh thổ Việt Nam là?", "hard", 8);
        insertAnswer(db, h4, "Sông Đồng Nai", true);
        insertAnswer(db, h4, "Sông Hồng", false);
        insertAnswer(db, h4, "Sông Cửu Long (Mekong)", false);
        insertAnswer(db, h4, "Sông Đà", false);
        linkQuestionCategory(db, h4, categoryId);

        String h5 = insertQuestion(db, "Hồ tự nhiên lớn nhất Việt Nam là?", "hard", 8);
        insertAnswer(db, h5, "Hồ Ba Bể", true);
        insertAnswer(db, h5, "Hồ Trị An", false);
        insertAnswer(db, h5, "Hồ Dầu Tiếng", false);
        insertAnswer(db, h5, "Hồ Tây", false);
        linkQuestionCategory(db, h5, categoryId);

        String h6 = insertQuestion(db, "Chiều dài biên giới đất liền Việt Nam - Lào khoảng bao nhiêu?", "hard", 8);
        insertAnswer(db, h6, "≈ 2.337 km", true);
        insertAnswer(db, h6, "≈ 1.200 km", false);
        insertAnswer(db, h6, "≈ 3.260 km", false);
        insertAnswer(db, h6, "≈ 1.650 km", false);
        linkQuestionCategory(db, h6, categoryId);

        String h7 = insertQuestion(db, "Điểm cực Bắc của Việt Nam (Lũng Cú) thuộc tỉnh nào?", "hard", 8);
        insertAnswer(db, h7, "Hà Giang", true);
        insertAnswer(db, h7, "Cao Bằng", false);
        insertAnswer(db, h7, "Lào Cai", false);
        insertAnswer(db, h7, "Lai Châu", false);
        linkQuestionCategory(db, h7, categoryId);

        String h8 = insertQuestion(db, "Quần đảo Trường Sa thuộc đơn vị hành chính nào của Việt Nam?", "hard", 8);
        insertAnswer(db, h8, "Tỉnh Khánh Hòa", true);
        insertAnswer(db, h8, "Tỉnh Quảng Ngãi", false);
        insertAnswer(db, h8, "Tỉnh Kiên Giang", false);
        insertAnswer(db, h8, "Tỉnh Bà Rịa–Vũng Tàu", false);
        linkQuestionCategory(db, h8, categoryId);

        String h9 = insertQuestion(db, "Phụ lưu lớn nhất của sông Hồng ở Việt Nam là?", "hard", 8);
        insertAnswer(db, h9, "Sông Đà", true);
        insertAnswer(db, h9, "Sông Lô", false);
        insertAnswer(db, h9, "Sông Gâm", false);
        insertAnswer(db, h9, "Sông Thái Bình", false);
        linkQuestionCategory(db, h9, categoryId);

        String h10 = insertQuestion(db, "Tỉnh nào của Việt Nam có biên giới cả với Lào và Campuchia?", "hard", 8);
        insertAnswer(db, h10, "Kon Tum", true);
        insertAnswer(db, h10, "Gia Lai", false);
        insertAnswer(db, h10, "Đắk Lắk", false);
        insertAnswer(db, h10, "Quảng Trị", false);
        linkQuestionCategory(db, h10, categoryId);
    }

    private static void seedLichSu(SQLiteDatabase db) {
        String categoryId = getCategoryId(db, "Lịch Sử");
        // Câu hỏi 1
        String q1 = insertQuestion(db, "Ai là vị vua đầu tiên của nước Việt Nam?", "easy", 6);
        insertAnswer(db, q1, "Đinh Bộ Lĩnh", true);
        insertAnswer(db, q1, "Lý Thái Tổ", false);
        insertAnswer(db, q1, "Trần Nhân Tông", false);
        insertAnswer(db, q1, "Quang Trung", false);
        linkQuestionCategory(db, q1, categoryId);
        String q2 = insertQuestion(db, "Chiến thắng Điện Biên Phủ diễn ra năm nào?", "easy", 6);
        insertAnswer(db, q2, "1954", true);
        insertAnswer(db, q2, "1968", false);
        insertAnswer(db, q2, "1975", false);
        insertAnswer(db, q2, "1945", false);
        linkQuestionCategory(db, q2, categoryId);

        String q3 = insertQuestion(db, "Ai đọc Tuyên ngôn Độc lập ngày 2/9/1945 tại Ba Đình?", "easy", 6);
        insertAnswer(db, q3, "Hồ Chí Minh", true);
        insertAnswer(db, q3, "Võ Nguyên Giáp", false);
        insertAnswer(db, q3, "Phạm Văn Đồng", false);
        insertAnswer(db, q3, "Trường Chinh", false);
        linkQuestionCategory(db, q3, categoryId);

        String q4 = insertQuestion(db, "Ai dời đô từ Hoa Lư ra Thăng Long năm 1010?", "easy", 6);
        insertAnswer(db, q4, "Lý Thái Tổ", true);
        insertAnswer(db, q4, "Lê Thánh Tông", false);
        insertAnswer(db, q4, "Trần Thái Tông", false);
        insertAnswer(db, q4, "Đinh Tiên Hoàng", false);
        linkQuestionCategory(db, q4, categoryId);

        String q5 = insertQuestion(db, "Cuộc khởi nghĩa Lam Sơn do ai lãnh đạo?", "easy", 6);
        insertAnswer(db, q5, "Lê Lợi", true);
        insertAnswer(db, q5, "Trần Hưng Đạo", false);
        insertAnswer(db, q5, "Quang Trung", false);
        insertAnswer(db, q5, "Phan Đình Phùng", false);
        linkQuestionCategory(db, q5, categoryId);

        String q6 = insertQuestion(db, "Năm nào giải phóng miền Nam, thống nhất đất nước?", "easy", 6);
        insertAnswer(db, q6, "1975", true);
        insertAnswer(db, q6, "1954", false);
        insertAnswer(db, q6, "1968", false);
        insertAnswer(db, q6, "1973", false);
        linkQuestionCategory(db, q6, categoryId);

        String q7 = insertQuestion(db, "Nhà nước Văn Lang do ai dựng nên theo truyền thuyết?", "easy", 6);
        insertAnswer(db, q7, "Hùng Vương", true);
        insertAnswer(db, q7, "An Dương Vương", false);
        insertAnswer(db, q7, "Thục Phán", false);
        insertAnswer(db, q7, "Lý Nam Đế", false);
        linkQuestionCategory(db, q7, categoryId);

        String q8 = insertQuestion(db, "Ai đánh bại quân Nam Hán trên sông Bạch Đằng năm 938?", "easy", 6);
        insertAnswer(db, q8, "Ngô Quyền", true);
        insertAnswer(db, q8, "Trần Hưng Đạo", false);
        insertAnswer(db, q8, "Lê Hoàn", false);
        insertAnswer(db, q8, "Lý Thường Kiệt", false);
        linkQuestionCategory(db, q8, categoryId);

        String q9 = insertQuestion(db, "Ai là tác giả \"Hịch tướng sĩ\"?", "easy", 6);
        insertAnswer(db, q9, "Trần Hưng Đạo", true);
        insertAnswer(db, q9, "Lý Thường Kiệt", false);
        insertAnswer(db, q9, "Nguyễn Trãi", false);
        insertAnswer(db, q9, "Phạm Ngũ Lão", false);
        linkQuestionCategory(db, q9, categoryId);

        String q10 = insertQuestion(db, "Ai là tác giả \"Bình Ngô đại cáo\"?", "easy", 6);
        insertAnswer(db, q10, "Nguyễn Trãi", true);
        insertAnswer(db, q10, "Nguyễn Du", false);
        insertAnswer(db, q10, "Lê Thánh Tông", false);
        insertAnswer(db, q10, "Phan Bội Châu", false);
        linkQuestionCategory(db, q10, categoryId);

// ===== HARD (10 câu) =====
        String h1 = insertQuestion(db, "Hiệp định Genève (1954) quy định lấy vĩ tuyến nào làm ranh giới quân sự tạm thời ở Việt Nam?", "hard", 8);
        insertAnswer(db, h1, "Vĩ tuyến 17", true);
        insertAnswer(db, h1, "Vĩ tuyến 16", false);
        insertAnswer(db, h1, "Vĩ tuyến 18", false);
        insertAnswer(db, h1, "Vĩ tuyến 19", false);
        linkQuestionCategory(db, h1, categoryId);

        String h2 = insertQuestion(db, "Ai là người biên soạn bộ \"Đại Việt sử ký toàn thư\"?", "hard", 8);
        insertAnswer(db, h2, "Ngô Sĩ Liên", true);
        insertAnswer(db, h2, "Lê Quý Đôn", false);
        insertAnswer(db, h2, "Phan Huy Chú", false);
        insertAnswer(db, h2, "Trần Quốc Vượng", false);
        linkQuestionCategory(db, h2, categoryId);

        String h3 = insertQuestion(db, "Chiến thắng Bạch Đằng thời Trần diễn ra năm nào?", "hard", 8);
        insertAnswer(db, h3, "1288", true);
        insertAnswer(db, h3, "1258", false);
        insertAnswer(db, h3, "1285", false);
        insertAnswer(db, h3, "1226", false);
        linkQuestionCategory(db, h3, categoryId);

        String h4 = insertQuestion(db, "Hội nghị Diên Hồng diễn ra dưới triều vua nào?", "hard", 8);
        insertAnswer(db, h4, "Trần Nhân Tông", true);
        insertAnswer(db, h4, "Trần Thánh Tông", false);
        insertAnswer(db, h4, "Lý Thánh Tông", false);
        insertAnswer(db, h4, "Lê Thánh Tông", false);
        linkQuestionCategory(db, h4, categoryId);

        String h5 = insertQuestion(db, "Ai chỉ huy chiến thắng Rạch Gầm – Xoài Mút (1785)?", "hard", 8);
        insertAnswer(db, h5, "Nguyễn Huệ (Quang Trung)", true);
        insertAnswer(db, h5, "Nguyễn Nhạc", false);
        insertAnswer(db, h5, "Nguyễn Ánh", false);
        insertAnswer(db, h5, "Trương Định", false);
        linkQuestionCategory(db, h5, categoryId);

        String h6 = insertQuestion(db, "Chiếu Cần Vương được ban bởi vị vua nào?", "hard", 8);
        insertAnswer(db, h6, "Vua Hàm Nghi", true);
        insertAnswer(db, h6, "Vua Đồng Khánh", false);
        insertAnswer(db, h6, "Vua Tự Đức", false);
        insertAnswer(db, h6, "Vua Thành Thái", false);
        linkQuestionCategory(db, h6, categoryId);

        String h7 = insertQuestion(db, "\"Bình Ngô đại cáo\" được ban bố vào năm nào?", "hard", 8);
        insertAnswer(db, h7, "1428", true);
        insertAnswer(db, h7, "1418", false);
        insertAnswer(db, h7, "1407", false);
        insertAnswer(db, h7, "1471", false);
        linkQuestionCategory(db, h7, categoryId);

        String h8 = insertQuestion(db, "Quốc hiệu Đại Cồ Việt đổi thành Đại Việt vào năm nào?", "hard", 8);
        insertAnswer(db, h8, "1054", true);
        insertAnswer(db, h8, "1010", false);
        insertAnswer(db, h8, "1226", false);
        insertAnswer(db, h8, "1428", false);
        linkQuestionCategory(db, h8, categoryId);

        String h9 = insertQuestion(db, "Hiệp định Paris về chấm dứt chiến tranh, lập lại hòa bình ở Việt Nam ký năm nào?", "hard", 8);
        insertAnswer(db, h9, "1973", true);
        insertAnswer(db, h9, "1968", false);
        insertAnswer(db, h9, "1975", false);
        insertAnswer(db, h9, "1954", false);
        linkQuestionCategory(db, h9, categoryId);

        String h10 = insertQuestion(db, "Ai là người sáng lập Hội Việt Nam Cách mạng Thanh niên (1925)?", "hard", 8);
        insertAnswer(db, h10, "Nguyễn Ái Quốc (Hồ Chí Minh)", true);
        insertAnswer(db, h10, "Phan Bội Châu", false);
        insertAnswer(db, h10, "Phan Châu Trinh", false);
        insertAnswer(db, h10, "Huỳnh Thúc Kháng", false);
        linkQuestionCategory(db, h10, categoryId);
    }

    private static void seedDoiSong(SQLiteDatabase db) {
        String categoryId = getCategoryId(db, "Đời Sống");
        // Câu hỏi 1
        String q1 = insertQuestion(db, "Loại thực phẩm nào giàu vitamin C nhất?", "easy", 6);
        insertAnswer(db, q1, "Cam", true);
        insertAnswer(db, q1, "Chuối", false);
        insertAnswer(db, q1, "Táo", false);
        insertAnswer(db, q1, "Nho", false);
        linkQuestionCategory(db, q1, categoryId);
        String q2 = insertQuestion(db, "Nước sôi ở nhiệt độ bao nhiêu (ở mực nước biển)?", "easy", 6);
        insertAnswer(db, q2, "100°C", true);
        insertAnswer(db, q2, "90°C", false);
        insertAnswer(db, q2, "80°C", false);
        insertAnswer(db, q2, "60°C", false);
        linkQuestionCategory(db, q2, categoryId);

        String q3 = insertQuestion(db, "Trong cà phê có chất kích thích chính nào?", "easy", 6);
        insertAnswer(db, q3, "Caffeine", true);
        insertAnswer(db, q3, "Nicotine", false);
        insertAnswer(db, q3, "Theobromine", false);
        insertAnswer(db, q3, "Melatonin", false);
        linkQuestionCategory(db, q3, categoryId);

        String q4 = insertQuestion(db, "Thực phẩm nào thường giàu chất xơ nhất?", "easy", 6);
        insertAnswer(db, q4, "Rau xanh", true);
        insertAnswer(db, q4, "Thịt heo", false);
        insertAnswer(db, q4, "Phô mai", false);
        insertAnswer(db, q4, "Đường trắng", false);
        linkQuestionCategory(db, q4, categoryId);

        String q5 = insertQuestion(db, "Bữa ăn nào thường được khuyên không nên bỏ?", "easy", 6);
        insertAnswer(db, q5, "Bữa sáng", true);
        insertAnswer(db, q5, "Bữa trưa", false);
        insertAnswer(db, q5, "Bữa tối", false);
        insertAnswer(db, q5, "Bữa phụ khuya", false);
        linkQuestionCategory(db, q5, categoryId);

        String q6 = insertQuestion(db, "Một giờ có bao nhiêu phút?", "easy", 6);
        insertAnswer(db, q6, "60", true);
        insertAnswer(db, q6, "65", false);
        insertAnswer(db, q6, "50", false);
        insertAnswer(db, q6, "55", false);
        linkQuestionCategory(db, q6, categoryId);

        String q7 = insertQuestion(db, "Có bao nhiêu tháng trong năm có 31 ngày?", "easy", 6);
        insertAnswer(db, q7, "7", true);
        insertAnswer(db, q7, "6", false);
        insertAnswer(db, q7, "5", false);
        insertAnswer(db, q7, "4", false);
        linkQuestionCategory(db, q7, categoryId);

        String q8 = insertQuestion(db, "Khi không có xà phòng và nước, cách khử khuẩn tay hiệu quả là?", "easy", 6);
        insertAnswer(db, q8, "Dung dịch rửa tay chứa cồn (≥60%)", true);
        insertAnswer(db, q8, "Nước muối sinh lý", false);
        insertAnswer(db, q8, "Nước sạch không cần gì thêm", false);
        insertAnswer(db, q8, "Dầu ăn", false);
        linkQuestionCategory(db, q8, categoryId);

        String q9 = insertQuestion(db, "Tết Dương lịch diễn ra vào ngày nào?", "easy", 6);
        insertAnswer(db, q9, "1/1", true);
        insertAnswer(db, q9, "30/4", false);
        insertAnswer(db, q9, "2/9", false);
        insertAnswer(db, q9, "1/5", false);
        linkQuestionCategory(db, q9, categoryId);

        String q10 = insertQuestion(db, "Thực phẩm nào giàu vitamin A trong các lựa chọn sau?", "easy", 6);
        insertAnswer(db, q10, "Cà rốt", true);
        insertAnswer(db, q10, "Cơm trắng", false);
        insertAnswer(db, q10, "Nước lọc", false);
        insertAnswer(db, q10, "Bánh mì", false);
        linkQuestionCategory(db, q10, categoryId);

// ===== HARD (10 câu) =====
        String h1 = insertQuestion(db, "Nhiệt độ khuyến nghị của ngăn mát tủ lạnh để bảo quản thực phẩm là?", "hard", 8);
        insertAnswer(db, h1, "Khoảng 1–4°C", true);
        insertAnswer(db, h1, "6–10°C", false);
        insertAnswer(db, h1, "-5–0°C", false);
        insertAnswer(db, h1, "10–15°C", false);
        linkQuestionCategory(db, h1, categoryId);

        String h2 = insertQuestion(db, "1 gram carbohydrate hoặc protein cung cấp khoảng bao nhiêu kcal?", "hard", 8);
        insertAnswer(db, h2, "4 kcal", true);
        insertAnswer(db, h2, "7 kcal", false);
        insertAnswer(db, h2, "9 kcal", false);
        insertAnswer(db, h2, "2 kcal", false);
        linkQuestionCategory(db, h2, categoryId);

        String h3 = insertQuestion(db, "Loại dầu nào có điểm bốc khói cao, phù hợp chiên rán nhiệt lớn?", "hard", 8);
        insertAnswer(db, h3, "Dầu cám gạo", true);
        insertAnswer(db, h3, "Dầu oliu extra virgin", false);
        insertAnswer(db, h3, "Bơ (butter)", false);
        insertAnswer(db, h3, "Dầu mè", false);
        linkQuestionCategory(db, h3, categoryId);

        String h4 = insertQuestion(db, "Giới hạn natri/ngày khuyến nghị cho người trưởng thành theo WHO là khoảng?", "hard", 8);
        insertAnswer(db, h4, "≤ 2.000 mg natri (~5g muối)", true);
        insertAnswer(db, h4, "≤ 4.000 mg natri", false);
        insertAnswer(db, h4, "≤ 1.000 mg natri", false);
        insertAnswer(db, h4, "≤ 500 mg natri", false);
        linkQuestionCategory(db, h4, categoryId);

        String h5 = insertQuestion(db, "Cách rã đông thịt an toàn nhất trong các lựa chọn sau?", "hard", 8);
        insertAnswer(db, h5, "Rã đông trong ngăn mát tủ lạnh", true);
        insertAnswer(db, h5, "Để ở nhiệt độ phòng qua đêm", false);
        insertAnswer(db, h5, "Ngâm nước nóng để nhanh mềm", false);
        insertAnswer(db, h5, "Phơi nắng cho nhanh tan đá", false);
        linkQuestionCategory(db, h5, categoryId);

        String h6 = insertQuestion(db, "Trứng gà bảo quản ngăn mát thường an toàn sử dụng trong khoảng?", "hard", 8);
        insertAnswer(db, h6, "3–5 tuần", true);
        insertAnswer(db, h6, "1 tuần", false);
        insertAnswer(db, h6, "2 tháng", false);
        insertAnswer(db, h6, "3 ngày", false);
        linkQuestionCategory(db, h6, categoryId);

        String h7 = insertQuestion(db, "Ký hiệu giặt '30°' trên nhãn quần áo có nghĩa là gì?", "hard", 8);
        insertAnswer(db, h7, "Giặt ở nhiệt độ tối đa 30°C", true);
        insertAnswer(db, h7, "Sấy trong 30 phút", false);
        insertAnswer(db, h7, "Vắt ở tốc độ 30%", false);
        insertAnswer(db, h7, "Ngâm 30 phút trước khi giặt", false);
        linkQuestionCategory(db, h7, categoryId);

        String h8 = insertQuestion(db, "Bao lâu nên thay bàn chải đánh răng một lần?", "hard", 8);
        insertAnswer(db, h8, "Khoảng 3 tháng/lần", true);
        insertAnswer(db, h8, "1 năm/lần", false);
        insertAnswer(db, h8, "6 tháng/lần", false);
        insertAnswer(db, h8, "1 tháng/lần", false);
        linkQuestionCategory(db, h8, categoryId);

        String h9 = insertQuestion(db, "Thời gian tối thiểu nên chà tay với xà phòng để làm sạch hiệu quả là?", "hard", 8);
        insertAnswer(db, h9, "Ít nhất 20 giây", true);
        insertAnswer(db, h9, "5 giây", false);
        insertAnswer(db, h9, "10 giây", false);
        insertAnswer(db, h9, "15 giây", false);
        linkQuestionCategory(db, h9, categoryId);

        String h10 = insertQuestion(db, "Chỉ số SPF tối thiểu khuyên dùng cho kem chống nắng hàng ngày là?", "hard", 8);
        insertAnswer(db, h10, "SPF 30", true);
        insertAnswer(db, h10, "SPF 10", false);
        insertAnswer(db, h10, "SPF 15", false);
        insertAnswer(db, h10, "SPF 100 là bắt buộc", false);
        linkQuestionCategory(db, h10, categoryId);
    }

    private static String getCategoryId(SQLiteDatabase db, String name) {
        Cursor cursor = db.rawQuery("SELECT id FROM categories WHERE name = ?", new String[]{name});
        String id = null;
        if (cursor.moveToFirst()) {
            id = String.valueOf(cursor.getInt(0));
        }
        cursor.close();
        return id;
    }

    private static String insertQuestion(SQLiteDatabase db, String content, String level, int timeLimit) {
        ContentValues values = new ContentValues();
        values.put("content", content);
        values.put("level", level);
        values.put("time_limit_seconds", timeLimit);
        values.put("is_active", 1);
        values.put("created_at", System.currentTimeMillis());
        long rowId = db.insert("questions", null, values);
        return String.valueOf(rowId);
    }

    private static void insertAnswer(SQLiteDatabase db, String questionId, String content, boolean isCorrect) {
        ContentValues values = new ContentValues();
        values.put("question_id", Long.valueOf(questionId));
        values.put("content", content);
        values.put("is_correct", isCorrect ? 1 : 0);
        db.insert("answers", null, values);
    }

    private static void linkQuestionCategory(SQLiteDatabase db, String questionId, String categoryId) {
        ContentValues values = new ContentValues();
        values.put("question_id", Long.valueOf(questionId));
        values.put("category_id", Long.valueOf(categoryId));
        db.insert("question_categories", null, values);
    }

    public static boolean isDbEmpty(SQLiteDatabase db) {
        boolean empty = true;
        Cursor c1 = db.rawQuery("SELECT COUNT(*) FROM categories", null);
        Cursor c2 = db.rawQuery("SELECT COUNT(*) FROM questions", null);
        Cursor c3 = db.rawQuery("SELECT COUNT(*) FROM answers", null);
        if (c1.moveToFirst() && c2.moveToFirst() && c3.moveToFirst()) {
            empty = (c1.getInt(0) == 0) && (c2.getInt(0) == 0) && (c3.getInt(0) == 0);
        }
        c1.close();
        c2.close();
        c3.close();
        return empty;
    }
}
