# Phần thiết kế — Google AI Studio (4 điểm)

Thư mục này là **gói nộp phần thiết kế UI/UX**, tách riêng khỏi source code Android.

## 1. Sản phẩm thiết kế

- Prototype: <https://ai.studio/apps/194983e5-8c79-4af3-aa33-7042b1294c8e>
- Tên: **VocabMaster - Học từ vựng tiếng Anh**
- 4 phân hệ: Từ vựng / Kiểm tra / Flashcard / Tiến độ
- Bảng màu: Dark Navy (`#0A0F24`, `#151B33`, `#6366F1`, `#34D399`, `#38BDF8`, `#FBBF24`)

## 2. Thành phần

| File / thư mục | Mô tả |
|---|---|
| `PROMPT_GOOGLE_AI_STUDIO.md` | System Instructions + prompt Build prototype dùng trên Google AI Studio |
| `screenshots/` | Ảnh chụp 4 màn hình prototype (xem checklist mục 3) |

## 3. Checklist ảnh cần bổ sung

| # | Màn hình | Tên file gợi ý |
|---|---|---|
| 1 | Từ vựng (thẻ tiến độ + danh sách từ) | `01_tu_vung.png` |
| 2 | Kiểm tra (câu hỏi + lưới đáp án 2x2) | `02_kiem_tra.png` |
| 3 | Flashcard (mặt trước hoặc mặt sau) | `03_flashcard.png` |
| 4 | Tiến độ (thống kê + theo cấp độ) | `04_tien_do.png` |

Cách chụp: mở link prototype → chọn từng tab → chụp toàn màn hình → lưu vào `screenshots/` với tên như trên.

> Hiện repo **chưa có file ảnh nào**. Phần thiết kế cần ảnh (hoặc video quay prototype) làm bằng chứng khi chấm.

## 4. Phần này KHÔNG bao gồm

- Không có code Kotlin/Android — code nằm trong gói `VocabMaster_SourceCode.zip`.
- `AppTheme.kt` và toàn bộ Compose UI là **source code**; chỉ lấy bảng màu/thiết kế từ prototype.

## 5. Đối chiếu thiết kế → source code

| Thiết kế trên AI Studio | File code tương ứng |
|---|---|
| Tab Từ vựng (header, thẻ tiến độ, tìm kiếm, chip lọc, danh sách từ) | `MainActivity.kt` (`VocabApp`, `WordItem`, `DauTrang`) |
| Màn Kiểm tra (pill câu x/5, lưới 2x2 A–D) | `QuizActivity.kt` |
| Màn Flashcard (thẻ lật 2 mặt, nút Lật/Nghe/Tiếp) | `FlashcardActivity.kt` |
| Tab Tiến độ (tỷ lệ hoàn thành, 4 thẻ, theo cấp độ) | `MainActivity.kt` (`ManHinhTienDo`) |
| Bảng màu Dark Navy | `AppTheme.kt` |

## 6. Khác biệt đã biết giữa prototype và app thật

- Prototype dùng 8 từ mẫu; app chạy Room với 50 từ mẫu.
- App có thêm **màn Đăng nhập / Đăng ký** (bổ sung sau, không có trong prototype).
- App có phân trang 15 từ/lần và trạng thái tải ở cuối danh sách.
