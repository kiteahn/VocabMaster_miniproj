# VocabMaster

Ứng dụng Android học từ vựng offline từ PDF, viết bằng Kotlin, Compose,
Room và Hilt. Android tối thiểu: 8.0 (API 26).

## Luồng sử dụng

1. **Home → Import PDF**: chọn PDF có lớp văn bản hoặc PDF scan. Ứng dụng trích xuất từ,
   tìm collocation và tạo thẻ tự động.
2. Mở tài liệu để đọc văn bản đã trích xuất, bật/tắt highlight và xử lý lại.
3. **Words / Phrases**: tìm kiếm, lọc CEFR, mức thành thạo, tần suất
   hoặc loại cụm từ.
4. **Review**: chạm để lật thẻ; vuốt trái/phải hoặc chọn Still learning / Know it.
5. **Cards / Edit**: sửa mặt trước, IPA và nội dung trả lời, giữ nguyên lịch ôn.
6. **Quiz modes**: trắc nghiệm, nhập đáp án, ghép cặp. Thẻ thiếu nghĩa được
   loại khỏi quiz cho đến khi người học bổ sung đáp án.
7. **Stats**: mức thành thạo, độ chính xác, thời gian học, biểu đồ ngày/tuần/tháng
   và lịch streak.

## Build và kiểm thử

Cần Android SDK 35 và **JDK 17** cho cả build và Android Lint. Đặt `JAVA_HOME`
đến JDK 17, không dùng Java 8 hoặc JDK 25 của Android Studio cho bộ kiểm tra này.
Lint hiện tại không nhận diện JDK 25. `local.properties` chứa đường dẫn SDK của máy.

```powershell
# Ví dụ khi dùng JDK đã tải trong lần xác minh này:
$env:JAVA_HOME = "$PWD\.verification\jdk17\jdk-17.0.20.1+1"
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:assembleDebugAndroidTest
# Khi emulator / thiết bị đã kết nối:
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:assembleRelease
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.
Release chưa ký: `app/build/outputs/apk/release/app-release-unsigned.apk`.
Kotlin được biên dịch trong tiến trình Gradle để tránh compiler daemon bị treo
trên môi trường hiện tại. Giới hạn 4 worker để giảm tranh chấp tài nguyên.

## Dữ liệu và lưu trữ

- 5.000 collocation tham chiếu, bao gồm seed ban đầu và một phần dữ liệu
  OpenSubtitles Collocations. Nguồn, giấy phép và cách chuyển đổi:
  [THIRD_PARTY_DATA.md](THIRD_PARTY_DATA.md).
- Từ điển CEFR hiện có 84 mục. Không suy đoán CEFR/IPA/nghĩa khi không có dữ liệu.
  Người học có thể bổ sung nghĩa vào thẻ. Không dùng API từ điển trực tuyến.
- PDF scan được nhận dạng tại thiết bị bằng ML Kit. Chất lượng phụ thuộc ảnh gốc; kiểm tra lại văn bản sau OCR.
- Reader hiển thị văn bản được trích xuất, không tái hiện bố cục trang PDF.
- Database v5 dùng liên kết nhiều-nhiều giữa từ/cụm từ và tài liệu.
  Xử lý lại cùng tài liệu không cộng tần suất lặp hoặc xóa lịch ôn.
- Migration v2 → v3 → v4 → v5 giữ dữ liệu, bổ sung liên kết, metadata OCR và lựa chọn từ/cụm từ.
  Không dùng destructive migration. Không có schema v1 để thiết kế migration v1.
- Xóa tài liệu giữ lại từ vựng và tiến độ đã học; không xóa PDF gốc.

## Kiểm tra hồi quy

- Unit tests: khoảng ôn SM-2, reset khi sai, sàn ease factor, thời điểm đến hạn,
  streak qua khoảng trống và ranh giới ngày/năm.
- Android tests: upsert không xóa thẻ, xử lý lại không nhân đôi tần suất,
  từ dùng chung nhiều tài liệu, cập nhật mastery/thống kê, tạo thẻ không trùng,
  migration giữ tiến độ, trích xuất PDF và điều hướng các màn hình.

Xem [REVIEW.md](REVIEW.md) để biết kết quả kiểm tra thực tế và giới hạn còn lại.


