# Review và hoàn thiện

## Các lỗi đã sửa

1. **P1 – Không có điểm khởi chạy:** thêm MainActivity, icon vector,
   navigation và các màn hình Compose.
2. **P1 – Mất flashcard khi xử lý lại:** thay REPLACE bằng upsert/update;
   xử lý từ/collocation và tạo thẻ trong transaction.
3. **P2 – Từ dùng chung không thuộc tài liệu thứ hai:** thêm bảng liên kết,
   migration v2 → v3, truy vấn theo liên kết và tính lại tần suất.
4. **P2 – Bấm trả lời nhiều lần làm bỏ qua thẻ:** khóa submission trong khi lưu,
   hiển thị lỗi và chỉ chuyển thẻ sau khi ghi thành công.
5. **P2 – Mastery/thời gian học không cập nhật:** ghi cùng transaction với lịch
   ôn và thống kê. Streak tính bằng ngày địa phương.
6. **P2 – Bộ lọc ghi đè nhau:** kết hợp truy vấn tìm kiếm với bộ lọc CEFR,
   mastery và loại collocation.
7. **P2 – Nghĩa và IPA từ điển bị bỏ qua:** đưa dữ liệu vào từ/thẻ;
   thể hiện rõ khi không có định nghĩa, loại thẻ thiếu đáp án khỏi quiz.
8. **P2 – Số thẻ đến hạn bị giữ ở thời điểm tạo Flow:** làm mới mốc thời gian
   mỗi phút; số liệu vẫn cập nhật khi database thay đổi.
9. **P2 – Collocation giả từ n-gram nối qua câu:** tạo n-gram trong từng câu,
   giữ token thay vì xóa từ ngắn rồi nối các từ không liền nhau.
10. **Release – Gson DTO có thể bị đổi tên field:** thêm ProGuard keep rules
    cho DTO dữ liệu từ điển.
11. **P1 – Trích xuất từ vựng lỗi ép kiểu:** JSON stop words được đọc thành
    `List<String>` rồi chuyển sang `Set`, thay vì ép `ArrayList` thành `Set`.
    Lỗi được phát hiện bằng kiểm thử import PDF trên emulator.
12. **Build/release:** bổ sung URI scheme cho intent PDF và xử lý đúng hai
    tham chiếu codec JPEG2000 tùy chọn của PDFBox khi chạy R8.
13. **P2 – Import URI file bị từ chối:** lấy tên/kích thước từ đường dẫn file
    và chỉ giữ quyền truy cập lâu dài đối với URI content.
14. **P2 – Vòng đời ảnh OCR:** chờ tác vụ ML Kit kết thúc trước khi giải phóng
    bitmap; truyền lỗi OCR thay vì âm thầm bỏ trang. Giới hạn render 12 triệu
    pixel mỗi trang và tối đa 300 trang.

## Các phần bổ sung theo kế hoạch

- Home, reader text có highlight, thư viện từ/cụm từ, review có flip/swipe,
  chỉnh sửa thẻ, quiz trắc nghiệm/typing/matching, dashboard tiến độ.
- File picker dùng Storage Access Framework, không xin quyền đọc toàn bộ bộ nhớ.
- Nhận intent mở PDF từ ứng dụng khác.
- OCR PDF scan tại thiết bị; lựa chọn/bỏ qua từ và cụm từ trước khi tạo thẻ.
- Migration liên tục từ v2 đến v5, giữ lịch ôn và thông tin nguồn tài liệu.
- 5.000 cụm tham chiếu có attribution; không gán nghĩa hoặc CEFR giả.
- Kiểm thử unit, Room/migration/PDF và điều hướng Compose.

## Kết quả kiểm tra

Xác minh ngày 16/09/2026 với JDK 17 và emulator Android 17 (API 37.1):

| Kiểm tra | Kết quả |
| --- | --- |
| `assembleDebug` | Thành công |
| `assembleDebugAndroidTest` | Thành công |
| `assembleRelease` (R8 + shrink resources) | Thành công; APK chưa ký |
| `testDebugUnitTest` | 6 test đạt, 0 lỗi |
| Android instrumentation | 9 test đạt, 0 lỗi |
| `lintDebug` | 0 lỗi, 87 cảnh báo, 1 thông tin |
| Dữ liệu collocation | 5.000 mục, 5.000 phrase duy nhất |

Android tests bao phủ bảo toàn flashcard khi upsert, xử lý lại không nhân đôi,
từ dùng chung nhiều tài liệu, mastery/thống kê, tạo thẻ không trùng, migration
v2 → v5, import PDF có text → tạo thẻ, OCR PDF chỉ chứa ảnh và điều hướng Compose.
Test migration tái tạo schema cũ bằng SQLite trên emulator này; chưa kiểm thử
trên thiết bị vật lý hoặc toàn bộ các phiên bản Android được hỗ trợ.

Các cảnh báo Lint gồm 48 đề xuất cập nhật dependency, 30 resource chưa dùng,
3 cảnh báo phiên bản AGP, 3 custom Lint check cũ và 3 cảnh báo trust manager
trong dependency BouncyCastle. Chưa xử lý hết các cảnh báo này.

Kết quả chi tiết:
- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/reports/lint-results-debug.html`
- `.verification/android-tests.txt` (`OK (9 tests)`)

APK cài thử: `app/build/outputs/apk/debug/app-debug.apk`.
APK release: `app/build/outputs/apk/release/app-release-unsigned.apk`.

## Giới hạn thực tế

- Từ điển CEFR/định nghĩa/IPA vẫn là tập seed 84 từ; corpus collocation bổ sung
  không cung cấp định nghĩa. Cụm tham chiếu chưa được biên tập thủ công từng mục.
- PDF scan dùng OCR tại thiết bị; độ chính xác phụ thuộc ảnh gốc. Reader dùng extracted text.
- Migration từ v1 chưa có vì không có schema v1 trong dự án.
- Gradle hiện cảnh báo AGP 8.5.2 được kiểm thử chính thức đến SDK 34 trong khi
  dự án dùng SDK 35; không tự động nâng toàn bộ toolchain khi chưa cần thiết.
- Release là APK chưa ký, chưa phát hành lên store.

