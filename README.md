# Học Từ Vựng (VocabMaster) — Mini Project

Ứng dụng Android học từ vựng tiếng Anh đơn giản, xây dựng bằng **Kotlin + Jetpack Compose + Room Database**.

Đây là **Mini Project của môn Lập trình ứng dụng di động**. Toàn bộ dự án được triển khai đúng theo kiến thức và cách trình bày trong 8 buổi học của môn: từ Kotlin cơ bản, Activity & Intent, giao diện Compose, danh sách LazyColumn, Menu/Dialog/Toast/Snackbar, đến Room Database cơ bản (Entity – DAO – Database – ViewModel).

Bảng đối chiếu chi tiết từng buổi học → vị trí áp dụng trong code: [docs/DOI_CHIEU_MON_HOC.md](docs/DOI_CHIEU_MON_HOC.md)

## Chức năng chính

- **Đăng nhập / Đăng ký offline**: tài khoản lưu trong Room (bảng `users`), mật khẩu băm PBKDF2, phiên đăng nhập lưu bằng SharedPreferences; Menu ⋮ → **Đăng xuất** để thoát.
- Hiển thị danh sách từ vựng (50 từ mẫu được thêm sẵn ở lần chạy đầu tiên).
- **Danh sách nạp theo trang**: mỗi lần 15 từ, kéo gần cuối danh sách tự nạp thêm; có trạng thái đang tải / hết dữ liệu / lỗi và nút thử lại.
- Tìm kiếm từ theo tiếng Anh hoặc nghĩa tiếng Việt.
- Sắp xếp danh sách A-Z / Z-A trong Menu ⋮ (Bài tập 1 — Buổi 7).
- Thêm từ mới bằng Dialog (có kiểm tra nhập thiếu → thông báo Toast).
- Sửa thông tin từ bằng Dialog.
- Đánh dấu "Đã học" / "Bỏ đánh dấu" cho từng từ; xem thống kê "Đã học x / Tổng số y từ".
- Đánh dấu từ yêu thích bằng ☆/★ và lọc "Chỉ xem từ yêu thích" (mở rộng sát môn: cùng cơ chế với Đã học).
- Nút **Nghe** ở từng từ: phát âm tiếng Anh bằng **Edge TTS** (giọng `en-US-AriaNeural`, chất lượng cao hơn TTS của máy); audio được cache lại nên lần sau phát ngay, khi không có mạng thì tự quay về TextToSpeech có sẵn của Android.
- Xóa một từ: có Dialog xác nhận, xóa xong hiện Snackbar có nút **Hoàn tác**.
- Xóa tất cả: qua Menu ⋮, bắt buộc xác nhận trước khi xóa.
- Menu ⋮ gồm: Thêm từ mới, Làm bài kiểm tra, Ôn tập Flashcard, Sắp xếp A-Z, Sắp xếp Z-A, Xóa tất cả, Giới thiệu, Đăng xuất.
- Mỗi từ có phiên âm IPA hiển thị ngay dưới từ (thêm trường theo mẫu Bài tập 4 — Buổi 8).
- Bài kiểm tra trắc nghiệm 5 câu ở một Activity riêng, xen kẽ hai chiều Anh→Việt và Việt→Anh: chọn đáp án, tô xanh đáp án đúng / đỏ đáp án sai, sai thì hiện Toast "Sai rồi! Đáp án đúng: ...", cuối bài hiện điểm và xếp loại (Giỏi / Khá / Trung bình / Yếu).
- Ôn tập Flashcard ở một Activity riêng: thẻ hai mặt (mặt trước: từ + phiên âm + nút Nghe; mặt sau: nghĩa + ví dụ), bấm để lật thẻ, chuyển từ tiếp theo.
- Trong mỗi thẻ từ có nút **Chia sẻ** (gửi nội dung từ qua ứng dụng khác) và **Tra từ điển** (mở trang Cambridge của từ) — đều dùng Implicit Intent của Buổi 4.
- Toàn bộ dữ liệu (từ vựng + tài khoản) lưu bằng Room Database (SQLite) nên đóng/mở lại ứng dụng vẫn còn nguyên.

## Cấu trúc project

```
app/src/main/java/com/vocabmaster
│
├── AppContainer.kt          Singleton cấp Database/DAO/Repository/Session dùng chung
├── AppTheme.kt              Bảng màu Dark Navy + theme Material 3
├── MainActivity.kt          Màn hình chính + toàn bộ giao diện Compose
├── AuthActivity.kt          Đăng nhập / Đăng ký (màn hình khởi động)
├── QuizActivity.kt          Màn hình Bài kiểm tra (mở bằng Intent)
├── FlashcardActivity.kt     Màn hình Ôn tập Flashcard (mở bằng Intent)
├── SpeechEngine.kt          Một TextToSpeech dùng chung cho cả app
├── EdgeTts.kt               Phát âm Edge TTS: cache MP3 + MediaPlayer + fallback
├── EdgeTtsClient.kt         WebSocket gọi dịch vụ Edge TTS của Microsoft
├── EdgeTtsDrm.kt            Sinh token Sec-MS-GEC cho Edge TTS
│
├── auth
│   ├── AuthValidation.kt    Chuẩn hoá tên đăng nhập + kiểm tra dữ liệu
│   ├── PasswordHasher.kt    Băm mật khẩu PBKDF2
│   └── SessionStore.kt      Lưu phiên đăng nhập (SharedPreferences)
│
├── database
│   ├── Word.kt              Entity Word (bảng "words") + danh sách từ mẫu
│   ├── WordDao.kt           DAO: CRUD + truy vấn phân trang + thống kê
│   ├── WordStats.kt         Model thống kê (đã học/tổng, theo cấp độ)
│   ├── User.kt              Entity User (bảng "users")
│   ├── UserDao.kt           DAO tài khoản
│   └── AppDatabase.kt       Room Database version 2 + MIGRATION_1_2
│
├── repository
│   ├── WordRepository.kt    Truy vấn từ vựng theo trang + ghi dữ liệu
│   ├── WordQuery.kt         Từ khoá + bộ lọc + kiểu sắp xếp
│   ├── WordPaging.kt        Chia trang + escape ký tự LIKE
│   └── UserRepository.kt    Đăng ký / đăng nhập / đăng xuất
│
└── viewmodel
    ├── VocabViewModel.kt        ViewModel nối giao diện với Repository
    ├── VocabViewModelFactory.kt
    ├── WordListUiState.kt       State danh sách (đang tải / còn dữ liệu / lỗi...)
    ├── AuthViewModel.kt         ViewModel đăng nhập / đăng ký
    └── AuthViewModelFactory.kt
```

Luồng dữ liệu: **Jetpack Compose → ViewModel → Repository → DAO → Room → SQLite**.

## Đăng nhập

- Lần đầu mở app: bấm **Đăng ký**, nhập tên đăng nhập (3–20 ký tự `a-z 0-9 _ .`), tên hiển thị, mật khẩu (từ 6 ký tự) rồi xác nhận mật khẩu.
- Tài khoản lưu offline trong bảng `users`; mật khẩu băm bằng `PBKDF2WithHmacSHA256` (120.000 vòng, salt 16 byte), không lưu mật khẩu gốc.
- Phiên đăng nhập lưu bằng SharedPreferences; Menu ⋮ → **Đăng xuất** để quay về màn đăng nhập.
- Nâng cấp DB từ version 1 lên 2 bằng `MIGRATION_1_2` (thêm bảng `users`), dữ liệu từ cũ được giữ nguyên.

## Công nghệ sử dụng

- Kotlin, Empty Activity template
- Jetpack Compose + Material 3 (không dùng XML Layout)
- Room Database 2.7.2 + KSP (version 2, có migration)
- Coroutines + Flow (theo Buổi 8)
- OkHttp 4.12 (WebSocket cho Edge TTS)
- PBKDF2 (`java.security`) + SharedPreferences cho đăng nhập offline
- Minimum SDK 26, Target SDK 35, JDK 17

## Cách chạy

1. Mở project bằng Android Studio.
2. Đợi Gradle Sync hoàn tất.
3. Nhấn **Run ▶** (Shift + F10), chọn Emulator hoặc điện thoại thật đã bật USB Debugging.
4. Lần đầu mở app: tạo tài khoản ở màn **Đăng ký**, sau đó đăng nhập để vào màn hình chính.

Kịch bản demo từng bước: [DEMO.md](DEMO.md)

## Ghi chú

- Phiên bản trước của repo (bản "Lumen — Final MVP" với Hilt, Navigation, seed 3.000 từ, API dịch...) đã được rút gọn về mức Mini Project theo yêu cầu môn học. Tài liệu của bản cũ được lưu tại `docs/legacy/` để tham khảo, không còn là tài liệu chính của dự án.
