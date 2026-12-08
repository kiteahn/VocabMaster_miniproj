# Đối chiếu kiến thức môn học → áp dụng trong dự án

Tài liệu này liệt kê từng buổi học của môn **Lập trình ứng dụng di động** và vị trí áp dụng cụ thể trong code của Mini Project "Học Từ Vựng", để tiện trình bày khi demo/báo cáo.

## Bảng đối chiếu theo buổi

| Buổi | Kiến thức trong slide | Áp dụng trong dự án | Vị trí trong code |
|---|---|---|---|
| 1 | Tạo project Empty Activity, Kotlin + Jetpack Compose, `@Composable`, `Text`, `Button`, `TextField`, State | Toàn bộ giao diện viết bằng Compose trong 4 Activity; không dùng XML Layout | `MainActivity.kt`, `AuthActivity.kt`, `QuizActivity.kt`, `FlashcardActivity.kt` |
| 2 | Biến `val/var`, kiểu dữ liệu, `if/else`, vòng lặp `for`, chuyển đổi kiểu | Vòng lặp hiển thị 4 đáp án quiz (`cacLuaChon.forEach`), điều kiện kiểm tra đáp án đúng/sai, tính tỷ lệ điểm; quiz xen kẽ hai chiều bằng điều kiện câu chẵn/lẻ (`cauHienTai % 2`) | `QuizActivity.kt` |
| 3 | Hàm, hàm trả về giá trị, `class`/`data class`, hàm xếp loại bằng `when` | Hàm `xepLoai(diem, tongSoCau)` trả về Giỏi/Khá/Trung bình/Yếu; hàm `taoCacLuaChon(...)`; `data class Word` | `QuizActivity.kt`, `database/Word.kt` |
| 4 | Activity, Explicit Intent, `putExtra`/`getIntExtra`, `finish()`; Implicit Intent (`ACTION_SEND`, `ACTION_VIEW` — Bài tập 6) | `MainActivity` mở `QuizActivity` (truyền `SO_CAU_HOI = 5` bằng `putExtra`, nhận bằng `getIntExtra`) và `FlashcardActivity` bằng Explicit Intent; nút Quay lại dùng `finish()`; nút Chia sẻ dùng `ACTION_SEND`, nút Tra từ điển mở Cambridge bằng `ACTION_VIEW` | `MainActivity.kt` (hàm `moManHinhKiemTra`, `moManHinhFlashcard`, `chiaSeTu`, `moTuDien`), `QuizActivity.kt`, `FlashcardActivity.kt` |
| 5 | `Column/Row/Box`, `Modifier`, `Spacer`, `OutlinedTextField`, `Button`, `remember` + `mutableStateOf`, Toast, kiểm tra dữ liệu nhập bằng `if/else` | Form Dialog thêm/sửa từ gồm 4 `OutlinedTextField`; toàn bộ State giao diện dùng `remember { mutableStateOf(...) }`; kiểm tra `isNotBlank()` trước khi lưu, sai thì hiện Toast | `MainActivity.kt` |
| 6 | Danh sách bằng `LazyColumn` + `items()`, `data class` cho phần tử, `Card` cho item, tìm kiếm bằng `filter { contains(ignoreCase = true) }` | Danh sách từ vựng bằng `LazyColumn`, mỗi từ là một `Card` (`WordItem`); ô tìm kiếm lọc danh sách đúng mẫu gợi ý trong slide; hàng chip lọc (Tất cả/Đã học/Chưa học/Yêu thích/Cấp A1/A2) bằng `LazyRow` + `filter` theo State; thanh tab dưới `NavigationBar` của Material 3: tab Từ vựng/Tiến độ chuyển bằng State, tab Kiểm tra/Flashcard mở Activity bằng Intent (Buổi 4) | `MainActivity.kt` |
| 7 | `TopAppBar` + `DropdownMenu` (Menu ⋮), `AlertDialog` (thêm dữ liệu / xác nhận xóa / giới thiệu), Toast khi thêm, `SnackbarHostState` + `rememberCoroutineScope` khi xóa, FAB "+", bài tập: Snackbar có Hoàn tác, Xóa tất cả phải xác nhận | Menu ⋮ gồm Thêm từ mới / Làm bài kiểm tra / Xóa tất cả / Giới thiệu; 4 Dialog (thêm, sửa, xóa một từ, xóa tất cả, giới thiệu); Toast "Đã thêm từ thành công"; Snackbar sau khi xóa có nút **Hoàn tác**; Xóa tất cả bắt buộc qua Dialog xác nhận | `MainActivity.kt` |
| 8 | Room cơ bản: `@Entity`, `@Dao` (`@Insert/@Query/@Update/@Delete`), `@Database` + Singleton `getDatabase()`, ViewModel + Factory, `Flow` + `stateIn` + `collectAsState()`, CRUD đầy đủ, tìm kiếm bằng dữ liệu thật | Bảng `words` (Entity `Word`, có trường `phonetic` thêm theo đúng mẫu Bài tập 4 của Buổi 8: thêm trường → cập nhật form thêm/sửa và danh sách); bảng `users` (Entity `User`) thêm ở version 2 cho đăng nhập offline, có `MIGRATION_1_2`; `WordDao` đủ 4 thao tác CRUD + truy vấn phân trang `LIMIT/OFFSET` + thống kê `COUNT/SUM/GROUP BY`; `AppDatabase` version 2 dùng đúng mẫu Singleton của slide; `VocabViewModel`/`AuthViewModel` + Factory viết tay (không dùng Hilt); giao diện tự cập nhật qua Flow. Repository mỏng (`WordRepository`, `UserRepository`) đặt giữa ViewModel và DAO để Activity không chứa câu SQL — xem mục cập nhật bên dưới. | `database/*`, `repository/*`, `viewmodel/*` |

## Phong cách trình bày theo slide

- Mỗi màn hình là một Activity kế thừa `ComponentActivity`, giao diện khai báo trong `setContent { ... }`.
- Các hàm `@Composable` của một màn hình đặt chung trong file của Activity đó (`MainActivity.kt` chứa cả `VocabApp`, `WordItem` và các Dialog — đúng mẫu "code mẫu hoàn chỉnh" ở cuối mỗi bài thực hành).
- Comment phân mục bằng banner `// ============================` kèm tiêu đề tiếng Việt, giống Buổi 7.
- Tên hàm/biến theo đúng domain tiếng Việt không dấu khi slide dùng vậy (`moManHinhKiemTra`, `danhSachTuMau`, `xepLoai`) và tiếng Anh đơn giản cho model (`Word`, `english`, `vietnamese`) như các ví dụ Student/Product trong slide.
- Menu dùng ký tự `⋮` và nút thêm dùng `+` trong `Text`, giống hệt mẫu Buổi 7; riêng thanh tab dưới dùng bộ `Icons` có sẵn ngay trong thư viện Material 3 (không cài thêm thư viện nào).
- Dữ liệu mẫu khai báo trực tiếp bằng `listOf(...)` trong code (50 từ), giống cách slide khai báo danh sách sinh viên mẫu.
- Sắp xếp A-Z / Z-A trong Menu là Bài tập 1 của Buổi 7, thực hiện bằng `sortedBy` / `sortedByDescending` trên danh sách đang hiển thị.

## Thiết kế giao diện bằng Google AI Studio (phần thiết kế của bài chấm)

- Bản thiết kế giao diện được tạo bằng **Google AI Studio (Build)**: https://ai.studio/apps/194983e5-8c79-4af3-aa33-7042b1294c8e — app mẫu tên "VocabMaster - Học từ vựng tiếng Anh", chạy dạng ứng dụng di động (khung điện thoại, thanh tab dưới 4 tab: Từ vựng / Kiểm tra / Flashcard / Tiến độ), dữ liệu mẫu 8 từ, lưu trạng thái bằng localStorage.
- Bảng màu của bản thiết kế được đưa nguyên vào code Android (`AppTheme.kt`): nền `#0A0F24`, thẻ `#151B33` bo góc 16dp, viền `#2E3A5F`, màu chính indigo `#6366F1`, emerald `#34D399` cho trạng thái Đã học, sky `#38BDF8` cho chip cấp độ, amber `#FBBF24` cho sao yêu thích, chữ phụ `#94A3B8`.
- Code Android bám theo thiết kế: cùng thanh tab 4 mục, cùng thẻ từ (phiên âm, chip cấp độ, chip Đã học, sao yêu thích, các nút Đã học/Nghe/Sửa/Xóa/Chia sẻ/Tra từ điển), cùng màn hình Tiến độ (4 thẻ thống kê, % hoàn thành, thống kê theo cấp độ). Khác biệt: bản thiết kế dùng 8 từ mẫu để trình bày, bản Android chạy thật với 50 từ trong Room Database; trên Android, tab Kiểm tra và Flashcard mở thành Activity riêng theo đúng kỹ thuật Intent của Buổi 4; app có thêm màn Đăng nhập/Đăng ký offline và danh sách nạp theo trang (không có trong prototype).
- Ngày 2026-11-05, theo yêu cầu "tạo lại hệt như mẫu" của Kite, giao diện Android đã được dựng lại chi tiết theo bản thiết kế: header chung cho cả 3 màn hình (ô logo "V" indigo, tiêu đề + dòng phụ, chip "VocabMaster"); thẻ tiến độ ở tab Từ vựng có chip % và 4 ô thống kê nhỏ bên trong (Tổng số từ/Đã học/Yêu thích/Chưa học); ô tìm kiếm và hàng chip lọc nằm chung một hàng ngang; thẻ từ có chip cấp độ viền sky và chip trạng thái ở hàng đầu tiên, hàng nút 4 nút (Đã học/Học từ này, Nghe, Sửa, Xóa) + Chia sẻ/Tra từ điển; tab Từ vựng có badge số lượng từ; màn Kiểm tra có pill "Câu x/5", thanh tiến độ, thẻ câu hỏi (nhãn chiều hỏi, nút nghe phát âm, phiên âm) và lưới đáp án 2×2 có chữ cái A–D, tô màu đúng/sai sau khi trả lời; màn Flashcard có pill "Thẻ x/y", thanh tiến độ, thẻ lớn (chip cấp độ, chip Đã học, sao yêu thích bấm được, nút Phát âm, mặt sau chia mục NGHĨA TIẾNG VIỆT/CÂU VÍ DỤ), hàng nút Lật thẻ/Nghe/Từ tiếp theo (indigo) và link "< Quay lại từ trước"; màn Tiến độ có thẻ "Tỷ lệ hoàn thành", hàng 4 thẻ thống kê có mô tả, thẻ cấp độ tính tỷ lệ đã học trong từng cấp, thẻ mẹo học từ và nút "Khôi phục dữ liệu mẫu ban đầu" (xác nhận bằng Dialog, gọi `VocabViewModel.khoiPhucDuLieuMau()`). Mọi phần trăm/số đếm đều tính từ dữ liệu thật trong Room, không ghi cứng theo số của bản thiết kế.

## Những gì đã rút gọn so với bản cũ (và lý do)

Bản cũ của repo ("Lumen — Final MVP") dùng nhiều kỹ thuật **không có trong 8 buổi học** và vượt xa mức Mini Project, nên đã được loại bỏ:

| Đã loại bỏ | Lý do |
|---|---|
| Hilt (Dependency Injection) + `VocabMasterApp` | Slide Buổi 8 tạo ViewModel bằng Factory viết tay, không dùng DI framework |
| Navigation Compose / NavHost nhiều tab | Slide dùng nhiều Activity + Intent (Buổi 4) |
| Kiến trúc nhiều lớp data/domain/di/ui (usecase, mapper, module DI) | Slide Buổi 8 chốt luồng rút gọn: Compose → ViewModel → DAO → Room; chỉ giữ lại **một lớp Repository mỏng** (thêm 2026-11-19) để tách câu SQL phân trang khỏi Activity |
| Migration Room v1→v6, nhiều bảng (flashcard, document, collocation, study session...) | Buổi 8 chỉ dạy Database version 1, một Entity; hiện chỉ còn **một migration v1→v2** thêm bảng `users` cho đăng nhập offline, không có các bảng còn lại |
| Seed 3.000 từ bằng file JSON + script sinh dữ liệu | Mức mini: 50 từ mẫu khai báo trong code |
| API dịch MyMemory (Retrofit/OkHttp), quyền INTERNET | Ngoài chương trình; ứng dụng mini chạy hoàn toàn offline |
| PDF/OCR (PDFBox, ML Kit), Coil, WorkManager, SM-2, cài đặt ngôn ngữ | Không thuộc 8 buổi học |
| Bộ test 49 bài (unit + instrumented) của kiến trúc cũ | Kiểm thử các tính năng đã gỡ bỏ; môn học không yêu cầu |

Tài liệu của bản cũ vẫn còn trong thư mục `docs/legacy/` để tham khảo khi cần.

## Cập nhật kiến trúc ngày 2026-11-19

Ba thay đổi dưới đây vẫn dùng đúng kỹ thuật của môn (Kotlin + Compose + Room + Flow), không thêm thư viện.

### 1. Phân trang thật ở tầng Room

- `WordDao.getWordsPage(...)` dùng **một câu SQL tham số hoá**: `WHERE` theo từ khoá (`LIKE ... ESCAPE '\'`) + bộ lọc, `ORDER BY CASE WHEN :sort ...` (có `id DESC` làm tiebreak), `LIMIT :limit OFFSET :offset`.
- `WordRepository.getPage(...)` gọi DAO; `VocabViewModel` giữ `WordListUiState` gồm `words`, `isLoading`, `isLoadingMore`, `isRefreshing`, `hasMore`, `error`.
- Đổi từ khoá/bộ lọc/sắp xếp: reset trang, xoá dữ liệu cũ, bỏ qua kết quả của truy vấn cũ (generation + debounce 200ms).
- Nạp trước khi còn 5 từ cuối; mỗi batch 15 từ.
- Thống kê (tab Tiến độ) tính bằng Flow `COUNT/SUM/GROUP BY` (`observeStats`, `observeLevelStats`) nên vẫn đúng khi danh sách mới tải một phần.
- Sau khi thêm/sửa/xoá: tải lại đúng cửa sổ đang hiển thị; xoá tất cả hoặc khôi phục dữ liệu mẫu: tải lại trang đầu.

### 2. Đăng nhập / đăng ký offline

- Bảng `users`: `id`, `username` (UNIQUE), `displayName`, `passwordHash`.
- `PasswordHasher` băm bằng `PBKDF2WithHmacSHA256`, 120.000 vòng, salt 16 byte, lưu dạng `pbkdf2:<iter>:<saltHex>:<hashHex>`.
- `SessionStore` lưu phiên bằng SharedPreferences (`vocab_session`), chỉ lưu id + tên hiển thị.
- `AppDatabase` nâng lên version 2 với `MIGRATION_1_2` (tạo bảng `users` + unique index), giữ nguyên bảng `words`.
- `AuthActivity` là màn hình khởi động; `MainActivity` kiểm tra phiên và có menu **Đăng xuất**.

### 3. Dùng chung đối tượng khởi tạo

- `AppContainer` (object) cấp `database`, `wordDao`, `wordRepository`, `userRepository`, `sessionStore` — mỗi thứ tạo một lần cho cả app.
- `SpeechEngine` (object) giữ một `TextToSpeech` dùng chung; trước đây mỗi Activity tạo engine rồi `shutdown()` khi rời màn hình.
- Factory ViewModel được tạo một lần trong `onCreate` thay vì tạo lại trong `setContent` mỗi lần recompose.

## Lưu ý về phiên bản thư viện

Slide Buổi 8 dùng ví dụ Room 2.8.0 và ghi rõ "phiên bản có thể thay đổi, dùng phiên bản tương thích với project". Dự án giữ Room **2.7.2** theo version catalog có sẵn của repo (tương thích với AGP 9.3.2 / Kotlin 2.2.10 của project), đúng tinh thần lưu ý đó.

## Nguyên tắc mở rộng ngoài slide (Kite chốt ngày 2026-11-05)

Dự án **được phép** có chi tiết ngoài nội dung 8 buổi học, với điều kiện **không vượt xa phạm vi môn**:

- Chỉ dùng lại các kỹ thuật đã học (State, Button, Dialog, Room CRUD, filter/sortedBy...) hoặc API hệ thống thật đơn giản.
- Không thêm thư viện mới, không thêm lớp kiến trúc nặng (không DI framework, không UseCase, không gọi API mạng). *Ngoại lệ do Kite yêu cầu ngày 2026-11-19: (1) Repository mỏng + phân trang thật ở tầng Room; (2) đăng nhập offline bằng bảng `users`; (3) phát âm dùng Edge TTS qua WebSocket (OkHttp) và cần quyền Internet, có fallback về TextToSpeech hệ thống.*
- Mỗi phần mở rộng phải trình bày được bằng kiến thức trong môn khi bị hỏi.

Đã áp dụng theo nguyên tắc này (Kite duyệt ngày 2026-11-05):

- Mở rộng dữ liệu mẫu lên 50 từ (chỉ thêm dữ liệu trong `listOf`, không đổi kỹ thuật).
- **Từ yêu thích**: trường `favorite: Boolean` trong Entity `Word`, đánh dấu bằng ☆/★ trên mỗi item và nút lọc "Chỉ xem từ yêu thích" — dùng đúng cơ chế Boolean + `@Update` + `filter` của tính năng Đã học.
- **Phát âm**: nút **Nghe** ở mỗi từ, ưu tiên **Edge TTS** (Microsoft, giọng `en-US-AriaNeural`) qua WebSocket để có giọng đọc tự nhiên; audio MP3 được cache theo từ trong `cacheDir` và phát bằng `MediaPlayer`. Nếu tải thất bại (không có mạng, hết thời gian chờ) thì tự gọi `TextToSpeech` có sẵn của Android (`Locale.US`). Hàm vào là `docTuTiengAnh(...)` ở cuối `MainActivity.kt`, phần xử lý nằm trong `EdgeTts.kt` / `EdgeTtsClient.kt` / `EdgeTtsDrm.kt`.
- **Thiết kế lại theo Google AI Studio (Kite duyệt ngày 2026-11-05)**: bảng màu dashboard tối trong `AppTheme.kt`; thanh tab dưới `NavigationBar` 4 tab, màn hình **Tiến độ** (thống kê tổng + theo cấp độ, tính bằng Flow `COUNT/SUM/GROUP BY` từ Room), hàng chip lọc bằng `LazyRow`, Flashcard thêm nút **Từ trước** và **Đánh dấu đã thuộc** (ghi xuống Room bằng `@Update` qua DAO). Tất cả chỉ dùng State + các Composable Material 3 có sẵn, không thêm thư viện.
- **Nạp thêm khi kéo xuống (Kite duyệt ngày 2026-11-05, nâng cấp ngày 2026-11-19)**: danh sách từ hiện theo trang 15 từ/lần, dùng `rememberLazyListState` + `snapshotFlow` theo dõi vị trí cuộn của `LazyColumn` (kỹ thuật danh sách của Buổi 6 kết hợp State của Buổi 5); kéo gần cuối thì ViewModel gọi Room lấy thêm 15 từ bằng `LIMIT/OFFSET` và nối vào danh sách hiện có, có dòng trạng thái "Đang tải thêm từ..." / "Đã hiển thị tất cả N từ" / lỗi + nút thử lại ở cuối danh sách. Dữ liệu vẫn nằm trong Room trên máy, không gọi mạng.
