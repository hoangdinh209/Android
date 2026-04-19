# CHANGELOG — Phiên bản 3 (thêm 5 chức năng mới)

## ⭐ Chức năng mới

### 1. Biểu tượng emoji cho danh mục 🍔
- Mỗi danh mục có icon emoji riêng: 🍔 Ăn uống, 🚗 Đi lại, 🛍️ Mua sắm, 💡 Hóa đơn, 💊 Sức khỏe, 🎮 Giải trí, 📚 Học tập, 🏠 Nhà ở, 💰 Lương, 🎁 Thưởng, 📈 Đầu tư, 🎀 Quà tặng
- Hiển thị trong danh sách giao dịch (ô vuông xám bên trái)
- Hiển thị trong Spinner khi thêm/sửa giao dịch

### 2. Ngân sách tháng + cảnh báo 💼
- Menu → **Ngân sách tháng** để đặt số tiền ngân sách cho tháng hiện tại
- Card ở trang chủ hiện tiến độ: "Đã chi 3.500.000đ / 5.000.000đ (70%)"
- Thanh progress bar đổi màu theo mức:
  - **Xanh**: dưới 80% ngân sách (ổn)
  - **Cam**: 80–100% (cảnh báo)
  - **Đỏ**: vượt 100% (vượt ngân sách)
- Bấm vào card → vào màn hình chi tiết

### 3. Xuất báo cáo CSV 📊
- Menu → **Xuất báo cáo CSV**
- Tạo file CSV chứa toàn bộ giao dịch (có tổng thu/chi/số dư cuối file)
- File có BOM UTF-8 → mở được tiếng Việt trên Excel
- Tự động mở share sheet để gửi qua Gmail, Zalo, Drive...
- Nếu đang bật lọc theo ngày, chỉ xuất giao dịch trong khoảng đó

### 4. Nhóm giao dịch theo ngày 📅
- Danh sách có section header: **Hôm nay**, **Hôm qua**, hoặc **Thứ Hai, 15/04/2026**
- Mỗi section header hiển thị tổng thu/chi của ngày
- Dễ xem chi tiêu theo ngày mà không cần lọc

### 5. Sao lưu / Khôi phục dữ liệu 💾
- Menu → **Sao lưu dữ liệu** → chọn nơi lưu file `.db` (qua Storage Access Framework)
- Menu → **Khôi phục dữ liệu** → chọn file backup → ghi đè database
- Dùng để chuyển dữ liệu giữa thiết bị, hoặc lưu trữ an toàn

## 🔧 Thay đổi kỹ thuật

- **Database version: 1 → 2**
  - Thêm bảng `budgets(id, user_id, month, amount)` với UNIQUE(user_id, month)
  - `onUpgrade` CHỈ thêm bảng mới, **KHÔNG xoá dữ liệu cũ** — user không cần xoá app, dữ liệu cũ vẫn còn nguyên
- Adapter `TransactionAdapter` được viết lại để hỗ trợ 2 view type (header/item)
- Thêm `FileProvider` trong Manifest (authority: `${applicationId}.fileprovider`) phục vụ share CSV
- Thêm Activity `BudgetActivity`

## 📦 Cấu trúc file mới/sửa

### File mới
```
util/CategoryIcons.java
util/CsvExporter.java
util/BackupManager.java
model/Budget.java
model/ListItem.java
activity/BudgetActivity.java
res/layout/activity_budget.xml
res/layout/item_section_header.xml
res/xml/file_paths.xml
```

### File sửa
```
database/DatabaseHelper.java          (bảng budgets + methods)
adapter/TransactionAdapter.java       (viết lại, multi-view-type + emoji)
activity/MainActivity.java            (viết lại, card budget + CSV + backup/restore)
activity/AddTransactionActivity.java  (spinner emoji)
activity/EditTransactionActivity.java (spinner emoji)
res/layout/activity_main.xml          (thêm card ngân sách)
res/layout/item_transaction.xml       (thêm TextView emoji)
res/menu/menu_main.xml                (thêm 4 item: budget, export, backup, restore)
AndroidManifest.xml                   (BudgetActivity + FileProvider)
```

## 🚀 Cách sử dụng

1. Giải nén `QuanLyThuChi-v3.zip`.
2. Mở Android Studio → **Open** → chọn thư mục.
3. Chờ Gradle sync (đã dùng cú pháp `alias(libs.plugins...)` tương thích Gradle 9 + AGP 9).
4. **Build → Rebuild Project** (bắt buộc để R class sinh ra các id mới).
5. Bấm **▶ Run**.

## ⚠️ Lưu ý

- Nếu trước đó bạn đã cài app v1 trên máy ảo/thật → app sẽ tự động nâng DB lên v2, dữ liệu cũ được giữ nguyên. **Không cần uninstall.**
- Khi dùng **Khôi phục dữ liệu**, app sẽ tự đăng xuất và yêu cầu đăng nhập lại (vì session hiện tại không còn khớp với DB mới).
- File CSV xuất ra lưu trong `cacheDir` → sẽ tự xoá khi dọn cache app. Hãy chia sẻ/lưu file qua Gmail/Drive ngay sau khi xuất.
- Backup DB là file binary `.db` — chỉ restore được vào app Quản lý Thu Chi, không mở bằng Excel được.

## 📋 Ánh xạ 5 chức năng → code

| Chức năng | Class chính |
|---|---|
| Emoji | `util/CategoryIcons.java` |
| Ngân sách | `activity/BudgetActivity.java` + `DatabaseHelper.setBudget/getBudget/getMonthlyExpense` |
| Xuất CSV | `util/CsvExporter.java` + `MainActivity.exportCsv()` |
| Nhóm theo ngày | `model/ListItem.java` + `TransactionAdapter.updateDataGrouped()` |
| Backup/Restore | `util/BackupManager.java` + `MainActivity.setupBackupRestoreLaunchers()` |
