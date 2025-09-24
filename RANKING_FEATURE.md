# 🏆 Tính Năng Bảng Xếp Hạng - QuizGame

## 📋 Tổng Quan

Tính năng bảng xếp hạng cho phép người dùng xem thứ hạng của mình và các người chơi khác dựa trên điểm số tổng cộng. Hệ thống sử dụng bảng `user_stats_total` để lưu trữ và truy vấn dữ liệu xếp hạng.

## 🎯 Tính Năng Chính

### 1. **Hiển Thị Bảng Xếp Hạng**
- Top 10 người chơi xuất sắc nhất
- Phân trang tự động khi cuộn xuống
- Thiết kế card đặc biệt cho hạng 1, 2, 3
- Hiển thị điểm số, độ chính xác, và thông tin người dùng

### 2. **Thiết Kế Giao Diện**
- **Header**: Tiêu đề với gradient đẹp mắt
- **Card Top 3**: Màu sắc và icon đặc biệt (🥇🥈🥉)
- **Card Thường**: Thiết kế đồng nhất với gradient xanh
- **Avatar**: Hiển thị avatar mặc định cho mỗi người dùng
- **Thống kê**: Điểm số, độ chính xác, số câu trả lời

### 3. **Phân Trang Thông Minh**
- Load 10 người dùng mỗi lần
- Tự động load thêm khi cuộn xuống cuối
- Hiển thị trạng thái loading
- Xử lý trường hợp không có dữ liệu

## 🗄️ Cấu Trúc Database

### Bảng `user_stats_total`
```sql
CREATE TABLE user_stats_total (
    user_id TEXT PRIMARY KEY,
    total_questions INTEGER NOT NULL DEFAULT 0,
    correct_answers INTEGER NOT NULL DEFAULT 0,
    total_score INTEGER NOT NULL DEFAULT 0,
    last_active INTEGER,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

### Query Xếp Hạng
```sql
SELECT ust.user_id, u.username, ust.total_score, ust.total_questions, 
       ust.correct_answers, ust.last_active,
       ROW_NUMBER() OVER (ORDER BY ust.total_score DESC, ust.correct_answers DESC, ust.last_active DESC) as rank_num
FROM user_stats_total ust 
JOIN users u ON u.id = ust.user_id 
WHERE ust.total_score > 0 
ORDER BY ust.total_score DESC, ust.correct_answers DESC, ust.last_active DESC
```

## 📁 Cấu Trúc File

### Layout Files
- `fragment_rank.xml` - Layout chính của fragment xếp hạng
- `item_rank.xml` - Layout cho mỗi item trong danh sách

### Java Classes
- `RankFragment.java` - Fragment chính quản lý UI và logic
- `RankAdapter.java` - Adapter cho RecyclerView
- `RankDao.java` - Data Access Object cho truy vấn database

### Drawable Resources
- `bg_header_rank.xml` - Background cho header
- `bg_rank_item.xml` - Background cho item thường
- `bg_rank_number.xml` - Background cho số thứ hạng
- `bg_rank_badge.xml` - Background cho badge top 3
- `ic_default_avatar.xml` - Icon avatar mặc định

## 🚀 Cách Sử Dụng

### 1. **Khởi Tạo Fragment**
```java
RankFragment rankFragment = new RankFragment();
// Fragment sẽ tự động load dữ liệu khi được tạo
```

### 2. **Refresh Dữ Liệu**
```java
rankFragment.refreshRanking();
```

### 3. **Xem Thứ Hạng Của User Hiện Tại**
```java
rankFragment.showCurrentUserRank();
```

## 🎨 Thiết Kế UI

### Màu Sắc
- **Header**: Gradient cam-đỏ (#FF8E53 → #FF6B6B)
- **Card Thường**: Gradient xanh (#357ABD → #4A90E2)
- **Top 1**: Vàng (#FFD700)
- **Top 2**: Bạc (#C0C0C0)
- **Top 3**: Đồng (#CD7F32)

### Layout Responsive
- Sử dụng ConstraintLayout cho layout chính
- CardView với corner radius 16dp
- Elevation khác nhau cho top 3 (12dp) và thường (6dp)
- Padding và margin hợp lý cho mobile

## ⚡ Performance

### Tối Ưu Hóa
- **Async Loading**: Sử dụng ExecutorService cho database operations
- **Pagination**: Load 10 items mỗi lần thay vì load tất cả
- **Memory Management**: Proper cleanup trong onDestroy()
- **Smooth Scrolling**: RecyclerView với LinearLayoutManager

### Database Index
- Index trên `user_stats_total.total_score` để tăng tốc query
- Composite index cho sorting (score, correct_answers, last_active)

## 🔧 Customization

### Thay Đổi Số Items Mỗi Trang
```java
private static final int PAGE_SIZE = 10; // Thay đổi số này
```

### Thay Đổi Màu Sắc
Chỉnh sửa các file drawable trong `res/drawable/`:
- `bg_header_rank.xml` - Màu header
- `bg_rank_item.xml` - Màu card thường
- `bg_rank_number.xml` - Màu số thứ hạng

### Thêm Thông Tin Hiển Thị
Chỉnh sửa `RankAdapter.RankItem` để thêm fields mới như:
- Thời gian chơi trung bình
- Số lần chơi
- Ngày đăng ký
- Level/rank tier

## 🐛 Troubleshooting

### Lỗi Thường Gặp
1. **Không hiển thị dữ liệu**: Kiểm tra database có dữ liệu trong `user_stats_total`
2. **Lỗi loading**: Kiểm tra database connection và query syntax
3. **UI không đẹp**: Kiểm tra các file drawable có tồn tại không

### Debug
- Sử dụng `CustomToast` để hiển thị thông báo lỗi
- Log database queries để debug
- Kiểm tra SharedPreferences cho user session

## 📈 Mở Rộng Tương Lai

### Tính Năng Có Thể Thêm
1. **Filter theo thời gian**: Xếp hạng theo tuần/tháng/năm
2. **Category ranking**: Xếp hạng theo chủ đề
3. **Achievement system**: Hệ thống thành tích
4. **Social features**: Chia sẻ thành tích
5. **Real-time updates**: Cập nhật real-time khi có điểm mới

### Database Optimization
1. **Caching**: Redis cache cho top rankings
2. **Materialized views**: Pre-computed rankings
3. **Partitioning**: Partition theo thời gian
4. **Read replicas**: Separate read database

---

**Tác giả**: AI Assistant  
**Ngày tạo**: 2024  
**Phiên bản**: 1.0  
**Trạng thái**: ✅ Hoàn thành
