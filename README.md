## QuizGame – Ứng dụng Trắc nghiệm (Android, Java)

### 1) Giới thiệu dự án
- Ứng dụng trắc nghiệm gồm 2 phần chính: trải nghiệm người chơi và bảng điều khiển ADMIN.
- Công nghệ: Android (Java), SQLite (sử dụng `SQLiteOpenHelper`), MPAndroidChart cho biểu đồ thống kê.
- Mục tiêu: quản lý ngân hàng câu hỏi, chủ đề; theo dõi xếp hạng và thống kê người dùng.

### 2) Kiến trúc tổng quan
- Tầng Data: `data/*Dao.java` truy vấn/ghi dữ liệu SQLite qua `db/QuizDbHelper.java`.
- Tầng UI: `ui/*` chứa `Activity`, `Fragment`, `Adapter`.
- Tầng Tiện ích: `util/*` (điều hướng, toast tuỳ biến, v.v.).
- Seed dữ liệu mặc định: `db/QuizDbSeeder.java` (admin mặc định, vài danh mục và câu hỏi mẫu).

### 3) Cấu trúc Database & Quan hệ
Tạo trong `db/QuizDbHelper.java`:
- Bảng `users` (id, username, password_hash, email?, role[USER|ADMIN], created_at)
- Bảng `categories` (id, name UNIQUE, slug UNIQUE)
- Bảng `questions` (id, content, level[easy|hard], time_limit_seconds, is_active, created_at)
- Bảng `answers` (id, question_id → questions.id, content, is_correct)  
  Ràng buộc: 1 câu hỏi chỉ có 1 đáp án đúng (`UNIQUE(question_id) WHERE is_correct=1`), `UNIQUE(question_id, content)`.
- Bảng `question_categories` (question_id → questions.id, category_id → categories.id) – quan hệ N-N.
- Bảng `user_sessions` (id, user_id → users.id, started_at, ended_at, total_questions, correct_count, score, mode)
- Bảng `session_answers` (id TEXT, session_id → user_sessions.id, question_id → questions.id, answer_id → answers.id?, is_correct, response_ms, answered_at)  
  Ràng buộc: `UNIQUE(session_id, question_id)`.
- Bảng `user_stats_total` (user_id PK → users.id, total_questions, correct_answers, total_score, last_active)
- Bảng `login_sessions` (id, user_id → users.id, token UNIQUE, created_at, expires_at?, last_seen_at, device_info?, ip?, revoked)

Quan hệ chính:
- users 1–N user_sessions
- user_sessions 1–N session_answers
- questions 1–N answers
- questions N–N categories (bảng nối question_categories)
- users 1–1 user_stats_total (tổng hợp tích luỹ)

Chỉ số/Index tiêu biểu:
- `idx_user_sessions_user` trên `user_sessions(user_id)`
- `idx_session_answers_session` trên `session_answers(session_id)`
- `idx_session_answers_question` trên `session_answers(question_id)`
- `uniq_users_email_not_null` bảo đảm email duy nhất khi có giá trị

### 4) Luồng hoạt động chính
1. Đăng nhập/Đăng ký: qua `AuthDAO`. Tạo phiên `LoginSessionDao` nếu cần.
2. Chơi game: UI lấy câu hỏi qua `QuestionDao` (lọc theo chủ đề/độ khó). Kết thúc lượt chơi, lưu `user_sessions` và chi tiết `session_answers`. Đồng thời cập nhật `user_stats_total` (tích luỹ tổng số câu, đúng, điểm, last_active).
3. Xếp hạng: `RankDao` đọc từ `user_stats_total`, cung cấp danh sách xếp hạng, top 3, thống kê điểm.
4. Thống kê ADMIN: `StatsDao` cung cấp tổng Users/Questions/Categories, phân phối độ khó, top chủ đề, DAU (Daily Active Users) và KPI (tỉ lệ đúng TB, lượt chơi hôm nay). Hiển thị tại `StatisticsFragment` bằng MPAndroidChart.
5. Điều hướng ADMIN: `AdminDashboardActivity` + `util/NavigationManager` quản lý Drawer và chuyển Fragment.

### 5) Chức năng ADMIN – Quản lý Danh mục (Category)
Màn hình: `fragment_category_management.xml` + `CategoryManagementFragment.java`

Các thao tác:
- Thêm Danh mục:
  1) Nhấn nút “+” (id `btnAddCategory`).
  2) Nhập tên danh mục (ứng dụng tự sinh `slug` trong `CategoryDao.addCategory`).
  3) Lưu -> Tên không rỗng, không trùng (kiểm tra `isCategoryExists`).
  4) Thành công sẽ cập nhật danh sách.
- Sửa Danh mục:
  1) Chọn danh mục trong danh sách.
  2) Nhấn “Sửa” (UI hiển thị dialog hoặc inline tuỳ triển khai).
  3) Nhập tên mới -> `CategoryDao.updateCategory` kiểm tra trùng tên (trừ chính nó), cập nhật `slug`.
  4) Lưu -> danh sách refresh.
- Xoá Danh mục:
  1) Chọn danh mục -> “Xoá”.
  2) Hệ thống xoá liên kết trong `question_categories` trước, sau đó xoá bản ghi trong `categories` (`CategoryDao.deleteCategory`).
  3) Thành công -> danh sách refresh.

Tìm kiếm & Phân trang:
- `CategoryDao.searchCategories(query)` – tìm theo tên, không phân biệt hoa thường.
- `CategoryDao.getCategoriesWithPagination(limit, offset)` – lấy trang danh mục.
- `CategoryDao.getTotalCategories()` – đếm tổng số lượng.

### 6) Chức năng ADMIN – Quản lý Câu hỏi (Question)
Màn hình: `QuestionManagementFragment.java` + `item_question_card.xml` + `dialog_add_question_admin.xml`

Các thao tác:
- Thêm Câu hỏi:
  1) Nhấn “Thêm câu hỏi”.
  2) Nhập nội dung, chọn độ khó (Dễ/Khó), thời gian giới hạn.
  3) Chọn danh mục gán cho câu hỏi (1..n), nhập 4 đáp án và đánh dấu 1 đáp án đúng.
  4) Lưu -> `QuestionDao.addQuestion`: insert `questions`, 4 bản ghi `answers`, và các bản ghi nối `question_categories`.
- Sửa Câu hỏi:
  1) Chọn câu hỏi -> “Sửa”.
  2) Cập nhật nội dung, độ khó, thời gian, danh mục, 4 đáp án (thay thế toàn bộ answers để đảm bảo nhất quán).
  3) Lưu -> `QuestionDao.updateQuestion`: update câu hỏi, xoá và chèn lại answers & liên kết danh mục.
- Xoá Câu hỏi:
  1) Chọn câu hỏi -> “Xoá”.
  2) `QuestionDao.deleteQuestion` xoá `answers`, `question_categories` và `questions` (trong transaction).

Tìm kiếm & Lọc & Phân trang:
- `QuestionDao.findQuestions(categoryName?, level?, search?, limit, offset)` – lọc theo tên danh mục, độ khó, nội dung LIKE, và phân trang.
- `QuestionDao.countQuestions(categoryName?, level?, search?)` – đếm số lượng theo filter để tính tổng trang.

### 7) Chức năng ADMIN – Thống kê (Statistics)
Màn hình: `StatisticsFragment.java` + `fragment_statistics.xml`
- Số liệu tổng quan: Users/Questions/Categories (đọc từ `StatsDao`).
- KPI:
  - Tỉ lệ đúng trung bình (Σcorrect_answers / Σtotal_questions từ `user_stats_total`).
  - Lượt chơi hôm nay (đếm `user_sessions` có `ended_at` trong ngày hiện tại).
- Biểu đồ:
  - Pie: phân phối câu hỏi theo độ khó (Dễ/Khó).
  - Bar: Top chủ đề theo số câu hỏi.
  - Line: DAU 7/30/90 ngày (RadioGroup đổi khoảng thời gian).

### 8) Điều hướng & Menu ADMIN
- `AdminDashboardActivity` chứa Drawer, số liệu nhanh và các thẻ thao tác.
- `util/NavigationManager` cung cấp:
  - `navigateToCategoryManagement()` – mở màn quản lý danh mục.
  - `navigateToQuestionManagement()` – mở màn quản lý câu hỏi.
  - `navigateToStatistics()` – mở màn thống kê.
  - `navigateToProfile()` – quay về `MainActivity`.
  - `navigateToUserManagement()` / `navigateToSystemSettings()` – hiển thị `CustomToast` “Chức năng đang được phát triển”.

### 9) Hướng dẫn chạy dự án
1. Mở dự án bằng Android Studio (Giraffe+). Gradle sẽ tải phụ thuộc (bao gồm MPAndroidChart).  
2. Chạy app trên thiết bị/AVD Android API 21+.
3. Lần chạy đầu DB sẽ được seed: ADMIN (tài khoản mặc định), một số danh mục/câu hỏi mẫu.

### 10) Ghi chú mở rộng/hiệu năng
- Đã bật khóa ngoại và thêm index quan trọng. Với dữ liệu lớn hơn, cân nhắc thêm index: `questions(level)`, `question_categories(category_id)`, `user_sessions(ended_at)`.
- Có thể mở rộng tìm kiếm, thêm thống kê theo chủ đề/độ khó, hoặc xuất dữ liệu.

### 11) Thư viện bên thứ ba
- MPAndroidChart: `com.github.PhilJay:MPAndroidChart:v3.1.0` – vẽ biểu đồ.
- Lottie (đã khai báo) – hiệu ứng (nếu dùng trong UI khác).

### 12) Liên hệ/đóng góp
- Vấn đề/bug/đề xuất: tạo issue/PR hoặc liên hệ chủ repository.


