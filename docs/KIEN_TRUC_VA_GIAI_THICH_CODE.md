# Tài liệu Kiến trúc, Giải thích Mã nguồn, Quan hệ XML và Luồng hoạt động — VocabMaster

Tài liệu này mô tả chi tiết cấu trúc dự án Android **VocabMaster** (`com.vocabmaster`), giải thích chức năng từng tệp mã nguồn Kotlin, mối quan hệ giữa các tệp cấu hình XML với giao diện Jetpack Compose, cũng như các luồng xử lý dữ liệu đầu–cuối.

---

## 1. Tổng quan Kiến trúc & Công nghệ

- **Ngôn ngữ & UI:** Kotlin `2.2.10`, 100% **Jetpack Compose** (`composeBom = 2024.09.00`) + Material 3 (không dùng layout XML truyền thống).
- **Cơ sở dữ liệu & Bất đồng bộ:** Room `2.7.2` (qua KSP `2.3.6`), Kotlin Coroutines `1.8.1` (`Flow`, `StateFlow`, `SharedFlow`).
- **Mạng & Phát âm:** OkHttp `4.12.0` (WebSocket cho Microsoft Edge TTS) kết hợp Android `TextToSpeech` làm dự phòng khi ngoại tuyến.
- **Bảo mật ngoại tuyến:** `PBKDF2WithHmacSHA256` (120.000 vòng, salt 16 byte) + `SharedPreferences`.
- **Mô hình phân lớp (3 tầng rõ ràng):**
  - **`core/`**: Tầng nền tảng dùng chung — lớp cha OOP (`BaseDao`, `BaseRepository`, `BaseViewModel`, `SingletonHolder`, `ViewModelFactory`), bảo mật, phát âm, theme/icon/navigation/component UI dùng chung.
  - **`data/`**: Tầng dữ liệu gồm **4 module SQLite/Room độc lập hoàn toàn** (`user`, `vocab`, `quiz`, `challenge`), mỗi module có cặp `Entity – Dao – Database – Repository` riêng.
  - **`ui/`**: Tầng giao diện (`Activity` + `@Composable`) và `ViewModel` theo từng màn hình/phân hệ (`auth`, `main`, `quiz`, `flashcard`, `challenge`), nối với `data/` và `core/` thông qua **`AppContainer.kt`**.

```mermaid
flowchart TD
    XML["XML Configs\n(AndroidManifest, themes, strings, ic_launcher)"] -->|Khai báo & nạp Activity| UI
    subgraph UI["Tầng ui/ (Activity, Compose Screens & ViewModels)"]
        Auth["AuthActivity + AuthViewModel"]
        Main["MainActivity + VocabViewModel\n(Chứa 4 tab: Từ vựng, QuizTabContent, FlashcardTabContent, ManHinhTienDo)"]
        QuizAct["QuizActivity (Wrapper) + QuizViewModel"]
        FlashAct["FlashcardActivity (Wrapper) + FlashcardViewModel"]
        ChalAct["ChallengeActivity + ChallengeViewModel"]
    end

    UI -->|Lấy singleton qua| DI["AppContainer.kt"]
    DI -->|Khởi tạo & cung cấp| Core["Tầng core/\n(base, security, speech, ui)"]
    DI -->|Khởi tạo & cung cấp| Data

    subgraph Data["Tầng data/ (4 Room Databases độc lập)"]
        UserDB["UserRepository → UserDatabase\n(vocab_users.db · bảng users)"]
        VocabDB["WordRepository → VocabDatabase\n(vocab_words.db · bảng words)"]
        QuizDB["QuizRepository → QuizDatabase\n(vocab_quiz.db · bảng quiz_results)"]
        ChalDB["ChallengeRepository → ChallengeDatabase\n(vocab_challenge.db · bảng challenges)"]
    end
```

---

## 2. Quan hệ giữa các tệp XML và Giao diện Jetpack Compose

Dự án không có thư mục `res/layout/*.xml` vì toàn bộ giao diện được vẽ bằng code Kotlin Jetpack Compose (`setContent { VocabTheme { ... } }`). Các tệp XML trong dự án đóng vai trò **cấu hình khởi động hệ thống Android, tài nguyên ứng dụng và khung cửa sổ ban đầu**:

| Tệp XML | Nội dung & Vai trò | Mối quan hệ với mã nguồn Kotlin |
|---|---|---|
| [`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml) | - Xin quyền `<uses-permission android:name="android.permission.INTERNET" />` để tải âm thanh Edge TTS.<br>- Khai báo `<queries>` cho `ACTION.TTS_SERVICE` (bắt buộc từ Android 11+ / SDK 30–35 để gọi được `TextToSpeech` hệ thống).<br>- Tắt sao lưu (`allowBackup="false"`), gắn icon `@drawable/ic_launcher`, tên `@string/app_name`, theme `@style/Theme.VocabMaster`.<br>- Khai báo 5 Activity: `.ui.auth.AuthActivity` (`LAUNCHER`, `exported="true"`, `adjustResize`), `.ui.main.MainActivity`, `.ui.quiz.QuizActivity`, `.ui.flashcard.FlashcardActivity`, `.ui.challenge.ChallengeActivity` (đều `exported="false"`). | Hệ điều hành Android đọc file này đầu tiên để khởi chạy `AuthActivity`. Các tên Activity và intent TTS trong `AppNavigator.kt`, `SpeechEngine.kt` phải khớp khai báo tại đây. |
| [`themes.xml`](../app/src/main/res/values/themes.xml) | Định nghĩa style `Theme.VocabMaster` kế thừa `android:Theme.Material.NoActionBar` (ẩn thanh ActionBar mặc định của Android), đặt `statusBarColor` và `navigationBarColor` trong suốt (`@android:color/transparent`), và `windowLightStatusBar = false`. | Được tham chiếu trong `AndroidManifest.xml` cho `<application>`, `AuthActivity` và `MainActivity`. Ngay khi `onCreate()` chạy, cả 5 Activity gọi `enableDarkEdgeToEdge()` (trong `AppNavigator.kt`) để đồng bộ thanh trạng thái trong suốt và icon trắng phía trên nền Compose `#0A0F24`. |
| [`strings.xml`](../app/src/main/res/values/strings.xml) | Chứa chuỗi `<string name="app_name">Học Từ Vựng</string>` (`translatable="false"`). | Được `AndroidManifest.xml` dùng làm nhãn hiển thị tên ứng dụng trên Launcher Android (`android:label="@string/app_name"`). |
| [`ic_launcher.xml`](../app/src/main/res/drawable/ic_launcher.xml) | Vector drawable `48dp x 48dp` vẽ biểu tượng quyển sách mở màu trắng trên nền tím `#5B4FCF`. | Được `AndroidManifest.xml` gắn vào `android:icon` và `android:roundIcon` cho icon app ngoài màn hình chính và splash screen mặc định. |

---

## 3. Chi tiết chức năng từng tệp cấu hình & mã nguồn

### 3.1. Cấu hình Gradle & ProGuard
- [`settings.gradle.kts`](../settings.gradle.kts): Khai báo kho tải thư viện (`google()`, `mavenCentral()`) cho plugin + dependencies và đặt `rootProject.name = "VocabMaster"`.
- [`build.gradle.kts`](../build.gradle.kts): Khai báo các plugin dùng chung ở cấp project (`android-application`, `kotlin-compose`, `ksp`) với `apply false`.
- [`gradle/libs.versions.toml`](../gradle/libs.versions.toml): Version Catalog tập trung toàn bộ phiên bản: AGP `9.3.2`, Kotlin `2.2.10`, KSP `2.3.6`, Compose BOM `2024.09.00`, Room `2.7.2`, Coroutines `1.8.1`, OkHttp `4.12.0`, JUnit `4.13.2`.
- [`app/build.gradle.kts`](../app/build.gradle.kts): Cấu hình `namespace = "com.vocabmaster"`, `applicationId = "com.vocabmaster"` (bản `debug` thêm hậu tố `.debug` → `com.vocabmaster.debug`), `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`, JDK 17, bật `compose = true`, `isMinifyEnabled = true` cho bản release và nạp toàn bộ dependencies.
- [`gradle.properties`](../gradle.properties) & [`app/proguard-rules.pro`](../app/proguard-rules.pro): Cấu hình bộ nhớ JVM / AndroidX (`useAndroidX=true`) và quy tắc giữ symbol khi R8 thu gọn bản release.

### 3.2. Điểm kết nối trung tâm (Service Locator)
- [`AppContainer.kt`](../app/src/main/java/com/vocabmaster/AppContainer.kt): Object singleton làm điểm lắp ráp duy nhất giữa `core/`, `data/` và `ui/`:
  - Cung cấp 4 instance Room Database (`userDatabase`, `vocabDatabase`, `quizDatabase`, `challengeDatabase`).
  - Khởi tạo an toàn luồng (double-checked locking) các singleton: `wordRepository`, `userRepository`, `quizRepository`, `challengeRepository`, `sessionStore` (`SessionStore`), `speechService` (`VocabSpeechManager`).

### 3.3. Tầng `core/` — Lớp nền tảng, Bảo mật, Âm thanh & UI dùng chung

#### Nhóm `core/base/` (OOP tái sử dụng)
- [`BaseDao.kt`](../app/src/main/java/com/vocabmaster/core/base/BaseDao.kt): Interface `BaseDao<T>` chứa các thao tác Room chung (`insert`, `insertOrReplace`, `insertAll`, `update`, `delete`) để 4 DAO kế thừa không lặp lại.
- [`BaseRepository.kt`](../app/src/main/java/com/vocabmaster/core/base/BaseRepository.kt): Chứa lớp trừu tượng `BaseRepository` (cung cấp `runInTransaction`, `runOnIo`, `safeDbCall` bảo toàn `CancellationException`) và `BaseCrudRepository<T, D : BaseDao<T>>` gói sẵn 5 thao tác CRUD.
- [`BaseViewModel.kt`](../app/src/main/java/com/vocabmaster/core/base/BaseViewModel.kt): Lớp cha của 5 ViewModel, cung cấp luồng thông báo `messages: SharedFlow<String>`, `emitMessage()`, `sendMessage()`, hàm `safeLaunch()` tự động bắt lỗi DB mà vẫn ném lại `CancellationException`, và `describeError()`.
- [`SingletonHolder.kt`](../app/src/main/java/com/vocabmaster/core/base/SingletonHolder.kt): Chứa `SingletonHolder<T, A>` (double-checked locking tổng quát) cho 4 lớp Database và `DatabaseFactory.build(...)` dùng `Room.databaseBuilder` trên `applicationContext`.
- [`ViewModelFactory.kt`](../app/src/main/java/com/vocabmaster/core/base/ViewModelFactory.kt): Generic `ViewModelFactory<VM : ViewModel>` thay thế việc tạo từng lớp Factory riêng cho mỗi ViewModel.

#### Nhóm `core/security/`
- [`AuthValidation.kt`](../app/src/main/java/com/vocabmaster/core/security/AuthValidation.kt): Hàm thuần chuẩn hóa và kiểm tra dữ liệu đăng nhập/đăng ký (`normalizeUsername`, `usernameError` 3–20 ký tự `[a-z0-9_.]`, `passwordError` tối thiểu 6 ký tự, `displayNameError`). Tách khỏi Android để chạy trực tiếp bằng JUnit.
- [`PasswordHasher.kt`](../app/src/main/java/com/vocabmaster/core/security/PasswordHasher.kt): Băm và xác minh mật khẩu bằng `PBKDF2WithHmacSHA256` (120.000 vòng, salt ngẫu nhiên 16 byte từ `SecureRandom`, key 256-bit) lưu theo chuỗi `"pbkdf2:<iterations>:<saltHex>:<hashHex>"`; so sánh thời gian hằng bằng `MessageDigest.isEqual`.
- [`SessionStore.kt`](../app/src/main/java/com/vocabmaster/core/security/SessionStore.kt): Lưu phiên đăng nhập cục bộ vào `SharedPreferences("vocab_session")` (`KEY_USER_ID`, `KEY_DISPLAY_NAME`), cung cấp `isLoggedIn()`, `userId()`, `displayName()`, `save()`, `clear()`.

#### Nhóm `core/speech/`
- [`SpeechService.kt`](../app/src/main/java/com/vocabmaster/core/speech/SpeechService.kt): Định nghĩa interface `SpeechService` (`speak(text)`, `stop()`) và lớp triển khai `VocabSpeechManager(context)` luôn giữ `applicationContext`. Khi phát âm, ưu tiên gọi `EdgeTts.phatAm()`; nếu thất bại thì tự fallback về `SpeechEngine` (`TextToSpeech` hệ thống) hoặc thông báo Toast khi thiếu cả mạng lẫn gói giọng tiếng Anh.
- [`EdgeTts.kt`](../app/src/main/java/com/vocabmaster/core/speech/EdgeTts.kt): Quản lý cache tệp MP3 theo SHA-256 trong `cacheDir/edge_tts`, gọi `EdgeTtsClient.synthesize` với timeout 15 giây (hủy job phát cũ trước khi phát từ mới), ghi atomic qua file `.tmp` rồi phát bằng `MediaPlayer`.
- [`EdgeTtsClient.kt`](../app/src/main/java/com/vocabmaster/core/speech/EdgeTtsClient.kt): Client OkHttp WebSocket kết nối tới endpoint Bing Edge TTS (`wss://speech.platform.bing.com/...`), gửi gói `speech.config` + SSML (`en-US-AriaNeural`, `audio-24khz-48kbitrate-mono-mp3`), thu gom chunk nhị phân có header `Path:audio` đến khi nhận `Path:turn.end`.
- [`EdgeTtsDrm.kt`](../app/src/main/java/com/vocabmaster/core/speech/EdgeTtsDrm.kt): Sinh token bảo mật `Sec-MS-GEC` (port thuật toán `edge-tts` SHA-256 + CS64 theo khung thời gian 300 giây) không phụ thuộc Android SDK.
- [`SpeechEngine.kt`](../app/src/main/java/com/vocabmaster/core/speech/SpeechEngine.kt): Giữ một `TextToSpeech` singleton duy nhất cho toàn app (ưu tiên `Locale.US`, fallback `Locale.ENGLISH`) để không phải khởi tạo lại engine mỗi lần đổi màn hình.

#### Nhóm `core/ui/`
- [`AppTheme.kt`](../app/src/main/java/com/vocabmaster/core/ui/AppTheme.kt): Định nghĩa bảng màu Dark Navy chuẩn Google AI Studio (`MauNen = #0A0F24`, `MauThe = #151B33`, `MauChinh = #6366F1`, `MauXanhLa = #34D399`, `MauXanhDuong = #38BDF8`, `MauVang = #FBBF24`, `MauDo = #EF4444`, `MauVien = #2E3A5F`, ...) cùng `VocabTheme`.
- [`AppIcons.kt`](../app/src/main/java/com/vocabmaster/core/ui/AppIcons.kt): Bộ `LucideIcons` vẽ vector thủ công chuẩn nét bo tròn `2dp` (`Volume2`, `Plus`, `Flame`, `Zap`, `LogOut`, `BookOpen`, `HelpCircle`, `Layers`, `BarChart3`, `Star`, `MoreVertical`, `Sparkles`, ...) không cần cài thêm thư viện icon ngoài.
- [`AppNavigator.kt`](../app/src/main/java/com/vocabmaster/core/ui/AppNavigator.kt): Tập trung Explicit & Implicit Intent dùng chung: `openMainTab()`, `openQuiz()`, `openFlashcard()`, `openChallenges()`, `logoutToAuth()` (clear session + mở `AuthActivity` không animation hệ thống), `shareWord()` (`Intent.ACTION_SEND`), `openDictionary()` (`Intent.ACTION_VIEW` tới từ điển Cambridge), kèm extension `ComponentActivity.enableDarkEdgeToEdge()` giữ icon thanh trạng thái màu trắng.
- [`CommonComponents.kt`](../app/src/main/java/com/vocabmaster/core/ui/CommonComponents.kt): Các thành phần UI tái sử dụng và đường cong chuyển động `AiStudioEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)`:
  - `VocabHeaderBar` & `DauTrang`: Thanh Header cố định (logo V phát sáng, `VocabMaster PRO`, lời chào, pill streak lửa & điểm XP, nút Đăng xuất).
  - `StyledBottomNav` & `BottomNavTab`: Thanh điều hướng 4 tab (`Từ vựng`, `Kiểm tra`, `Flashcard`, `Tiến độ`) có huy hiệu đếm từ (giới hạn `99+`), thanh sáng đỉnh `#6366F1` và hiệu ứng scale/màu `200ms`.
  - `WordItem`: Thẻ từ vựng (nút phát âm có hiệu ứng pulse, badge loại từ `inferPartOfSpeech()` + cấp độ CEFR, ngôi sao nảy spring, khung nghĩa/ví dụ tô đậm từ khóa, pill `Chưa học`/`Đã học`, sửa/xóa/chia sẻ/`Từ điển`).
  - `WordFormDialog` & `ModalInputField`: Hộp thoại thêm/sửa từ có hiệu ứng xuất hiện scale/fade `200ms`, chọn mức độ A1–B2, 2 checkbox `Đánh dấu đã học` / `Yêu thích` và tự điền mặc định IPA/câu ví dụ khi bỏ trống.
  - `ConfirmDialog`, `ChipLoc`, `OThongKeNho`, `TheThongKe`, `InPhoneTopToast` (thông báo pill nổi trên đỉnh giống `App.tsx`).

### 3.4. Tầng `data/` — 4 Cơ sở dữ liệu Room độc lập

1. **Module Tài khoản (`data/user/` — `vocab_users.db`):**
   - [`User.kt`](../app/src/main/java/com/vocabmaster/data/user/User.kt): Entity bảng `users` (`id`, `username` UNIQUE, `displayName`, `passwordHash`).
   - [`UserDao.kt`](../app/src/main/java/com/vocabmaster/data/user/UserDao.kt): Kế thừa `BaseDao<User>`, thêm `findByUsername()` và `findById()`.
   - [`UserDatabase.kt`](../app/src/main/java/com/vocabmaster/data/user/UserDatabase.kt): RoomDatabase version 1 quản lý `User`.
   - [`UserRepository.kt`](../app/src/main/java/com/vocabmaster/data/user/UserRepository.kt): Xử lý `register()`, `login()`, `logout()` với kết quả `AuthResult.Success / Failure` và lưu phiên vào `SessionStore`.

2. **Module Kho từ vựng (`data/vocab/` — `vocab_words.db`):**
   - [`Word.kt`](../app/src/main/java/com/vocabmaster/data/vocab/Word.kt): Entity bảng `words` (`id`, `english`, `phonetic`, `vietnamese`, `example`, `level`, `learned`, `favorite`) có index trên 4 cột tìm kiếm/lọc, kèm `danhSachTuMau()` gồm 50 từ mẫu A1/A2.
   - [`WordDao.kt`](../app/src/main/java/com/vocabmaster/data/vocab/WordDao.kt): Kế thừa `BaseDao<Word>`, cung cấp `getWordsPage()` (tìm kiếm `LIKE ... ESCAPE '\'`, lọc 6 chế độ, sắp xếp A–Z/Z–A/Mới nhất), `observeStats()`, `observeLevelStats()`.
   - [`VocabDatabase.kt`](../app/src/main/java/com/vocabmaster/data/vocab/VocabDatabase.kt): RoomDatabase version 1 quản lý `Word`.
   - [`WordQuery.kt`](../app/src/main/java/com/vocabmaster/data/vocab/WordQuery.kt): Enum `WordFilter`, `WordSort` và `WordQuery(keyword, filter, sort)`.
   - [`WordPaging.kt`](../app/src/main/java/com/vocabmaster/data/vocab/WordPaging.kt): Logic phân trang (`PAGE_SIZE = 15`), `escapeLike()` / `patternOf()` chống ký tự đại diện SQL `%`/`_`, `mergeLoaded()` khử trùng ID, `slicePage()` dùng kỹ thuật `limit + 1` để tính chính xác `hasMore`.
   - [`WordStats.kt`](../app/src/main/java/com/vocabmaster/data/vocab/WordStats.kt): `WordStats` (tính `unlearned`, `learnedPercent`) và `LevelStat` (tính `percent`).
   - [`WordRepository.kt`](../app/src/main/java/com/vocabmaster/data/vocab/WordRepository.kt): Cung cấp Flow `stats`, `levelStats`, phân trang `getPage()`, `seedIfEmpty()` được đồng bộ bằng `Mutex` để tránh nạp trùng hoặc trả danh sách rỗng khi nhiều ViewModel khởi chạy cùng lúc, và `restoreSampleData()`.

3. **Module Bài kiểm tra (`data/quiz/` — `vocab_quiz.db`):**
   - [`QuizResult.kt`](../app/src/main/java/com/vocabmaster/data/quiz/QuizResult.kt): Entity `quiz_results` (`id`, `userId`, `score`, `totalQuestions`, `rank`, `completedAt`) và model `QuizStats` (tính `averagePercent`).
   - [`QuizDao.kt`](../app/src/main/java/com/vocabmaster/data/quiz/QuizDao.kt): Truy vấn lịch sử 20 lần gần nhất `observeHistory()`, tổng hợp `observeStats()` và `deleteByUser()`.
   - [`QuizDatabase.kt`](../app/src/main/java/com/vocabmaster/data/quiz/QuizDatabase.kt): RoomDatabase version 1 quản lý `QuizResult`.
   - [`QuizLogic.kt`](../app/src/main/java/com/vocabmaster/data/quiz/QuizLogic.kt): Hàm thuần `generateChoices()` rút đáp án nhiễu từ toàn bộ kho từ (lọc rỗng, loại trùng lặp, loại đáp án đúng) và `rankScore()` (`>=80% Giỏi`, `>=65% Khá`, `>=50% Trung bình`, còn lại `Yếu`).
   - [`QuizRepository.kt`](../app/src/main/java/com/vocabmaster/data/quiz/QuizRepository.kt): Lưu kết quả, theo dõi lịch sử/thống kê và xóa lịch sử theo `userId`.

4. **Module Thử thách (`data/challenge/` — `vocab_challenge.db`):**
   - [`Challenge.kt`](../app/src/main/java/com/vocabmaster/data/challenge/Challenge.kt): Enum `ChallengeType` (`LEARN_WORDS`, `FAVORITE_WORDS`, `COMPLETE_QUIZ`, `PERFECT_QUIZ`, `REVIEW_FLASHCARD`), Entity `challenges` (unique theo `(userId, code)`), kèm 6 nhiệm vụ mặc định trong `defaultChallengesFor()`.
   - [`ChallengeDao.kt`](../app/src/main/java/com/vocabmaster/data/challenge/ChallengeDao.kt): Quan sát thử thách, tính tổng điểm đã hoàn thành `observeTotalPoints()`, tìm thử thách chưa xong `getPendingByType()`.
   - [`ChallengeDatabase.kt`](../app/src/main/java/com/vocabmaster/data/challenge/ChallengeDatabase.kt): RoomDatabase version 1 quản lý `Challenge`.
   - [`ChallengeRepository.kt`](../app/src/main/java/com/vocabmaster/data/challenge/ChallengeRepository.kt): Tự nạp 6 thử thách qua `seedIfEmpty()`, cập nhật tiến độ `recordProgress()` trong transaction và trả về danh sách thử thách vừa hoàn thành, hỗ trợ `resetChallenges()`.

### 3.5. Tầng `ui/` — Giao diện & ViewModel

- **Đăng nhập / Đăng ký (`ui/auth/`):**
  - [`AuthViewModel.kt`](../app/src/main/java/com/vocabmaster/ui/auth/AuthViewModel.kt): Quản lý `AuthUiState` (`AuthMode.LOGIN / REGISTER`), validate trước khi gửi xuống `UserRepository`, hỗ trợ `quickDemoLogin()` (`hocvien / 123456`) và `quickSampleRegister()`.
  - [`AuthActivity.kt`](../app/src/main/java/com/vocabmaster/ui/auth/AuthActivity.kt): Launcher kiểm tra `isLoggedIn()` (đã đăng nhập thì vào thẳng `MainActivity` không transition hệ thống); dựng giao diện Auth khớp `AuthScreen.tsx` với animation xuất hiện `AiStudioEase` + spring tab `SlidingAuthTabs`.
- **Màn hình chính hợp nhất 4 tab (`ui/main/`):**
  - [`WordListUiState.kt`](../app/src/main/java/com/vocabmaster/ui/main/WordListUiState.kt): State danh sách từ vựng (`words`, `isLoading`, `isLoadingMore`, `isRefreshing`, `hasMore`, `error`).
  - [`VocabViewModel.kt`](../app/src/main/java/com/vocabmaster/ui/main/VocabViewModel.kt): Khởi tạo `seedIfEmpty()`, quản lý tìm kiếm debounce 200ms kèm `generation` chống race-condition kết quả cũ, phân trang `loadMore()`, CRUD từ vựng, đổi trạng thái Đã học/Yêu thích đồng thời gọi `ChallengeRepository.recordProgress()`.
  - [`MainActivity.kt`](../app/src/main/java/com/vocabmaster/ui/main/MainActivity.kt): Chứa `VocabApp` với **một `Scaffold` duy nhất** giữ cố định `VocabHeaderBar` + `StyledBottomNav`, hiển thị `InPhoneTopToast`, chuyển đổi mượt 4 tab (`0: Từ vựng`, `1: QuizTabContent`, `2: FlashcardTabContent`, `3: ManHinhTienDo`) qua `AnimatedContent`, nút nổi `+` `48dp`, menu `⋮` cạnh ô tìm kiếm, các dialog `WordFormDialog` / `ConfirmDialog` / Xóa hết / Khôi phục / Đăng xuất.
  - [`ProgressScreen.kt`](../app/src/main/java/com/vocabmaster/ui/main/ProgressScreen.kt): Hàm `@Composable ManHinhTienDo` hiển thị banner `TỶ LỆ HOÀN THÀNH`, 4 ô thống kê (`Tổng số từ`, `Đã học`, `Chưa học`, `Yêu thích`), thanh tiến độ theo cấp độ CEFR (`Cấp A1`, `Cấp A2`), thẻ `Thử thách & Kiểm tra` mở `ChallengeActivity`, thẻ tài khoản & Đăng xuất, nút khôi phục 50 từ mẫu.
- **Trắc nghiệm Quiz (`ui/quiz/`):**
  - [`QuizViewModel.kt`](../app/src/main/java/com/vocabmaster/ui/quiz/QuizViewModel.kt): Lưu `QuizUiState` gồm danh sách câu hỏi, lựa chọn, điểm, trạng thái đã trả lời và `answerHistory` (`QuizAnswerReview`); ghi `QuizResult` và cập nhật thử thách `COMPLETE_QUIZ` / `PERFECT_QUIZ` khi xong câu cuối.
  - [`QuizActivity.kt`](../app/src/main/java/com/vocabmaster/ui/quiz/QuizActivity.kt): Chứa `@Composable QuizTabContent` (được nhúng trực tiếp vào `MainActivity` và cũng bọc trong `QuizScreen` của `QuizActivity`), hỗ trợ 2 chiều EN→VI / VI→EN, hiệu ứng đổi màu đáp án `200ms`, màn hình kết quả + danh sách `"Chi tiết các câu hỏi:"`.
- **Thẻ nhớ Flashcard 3D (`ui/flashcard/`):**
  - [`FlashcardViewModel.kt`](../app/src/main/java/com/vocabmaster/ui/flashcard/FlashcardViewModel.kt): Xáo trộn từ vựng từ `WordRepository`, lật thẻ ghi nhận tiến độ `REVIEW_FLASHCARD`, chuyển từ có trễ `150ms` nếu thẻ đang ngửa mặt sau để lật về mặt trước mượt, cập nhật yêu thích/đã thuộc và `syncIfCountChanged()`.
  - [`FlashcardActivity.kt`](../app/src/main/java/com/vocabmaster/ui/flashcard/FlashcardActivity.kt): Chứa `@Composable FlashcardTabContent` (dùng trong `MainActivity` và `FlashcardScreen`), thực hiện xoay 3D quanh trục Y (`rotationY` `0f ↔ 180f`, `500ms`) hiển thị mặt trước (cấp độ, loại từ, sao, IPA, phát âm) và mặt sau (nghĩa Việt, ví dụ, nút `Đánh dấu đã thuộc`).
- **Thử thách & Lịch sử Quiz (`ui/challenge/`):**
  - [`ChallengeViewModel.kt`](../app/src/main/java/com/vocabmaster/ui/challenge/ChallengeViewModel.kt): Quan sát 6 thử thách, tổng điểm thưởng, thống kê & lịch sử Quiz; hỗ trợ `resetChallenges()` và `clearQuizHistory()`.
  - [`ChallengeActivity.kt`](../app/src/main/java/com/vocabmaster/ui/challenge/ChallengeActivity.kt): Màn hình phụ hiển thị `VocabHeaderBar`, 3 thẻ thống kê Quiz/Thử thách, thanh tiến độ từng nhiệm vụ kèm nút `Đặt lại`, lịch sử các lần làm Quiz kèm nút `Xóa lịch sử` và nút `Quay lại`.

### 3.6. Bộ kiểm thử đơn vị (`app/src/test/`)
- [`AuthValidationTest.kt`](../app/src/test/java/com/vocabmaster/core/security/AuthValidationTest.kt): Kiểm tra chuẩn hóa username và thông báo lỗi username/password/displayName.
- [`PasswordHasherTest.kt`](../app/src/test/java/com/vocabmaster/core/security/PasswordHasherTest.kt): Kiểm tra salt ngẫu nhiên khác nhau, xác minh đúng/sai mật khẩu và định dạng hash hỏng.
- [`EdgeTtsDrmTest.kt`](../app/src/test/java/com/vocabmaster/core/speech/EdgeTtsDrmTest.kt): Kiểm tra thuật toán sinh token `Sec-MS-GEC` khớp với định dạng chuẩn từ Python `edge-tts`.
- [`ChallengeTest.kt`](../app/src/test/java/com/vocabmaster/data/challenge/ChallengeTest.kt): Kiểm tra tỷ lệ tiến độ và danh sách 6 thử thách mặc định.
- [`QuizLogicTest.kt`](../app/src/test/java/com/vocabmaster/data/quiz/QuizLogicTest.kt): Kiểm tra sinh đáp án nhiễu không trùng/rỗng, đủ số lựa chọn và thang xếp loại `rankScore()`.
- [`WordPagingTest.kt`](../app/src/test/java/com/vocabmaster/data/vocab/WordPagingTest.kt): Kiểm tra escape ký tự SQL `LIKE`, gộp trang `mergeLoaded()` và logic `slicePage()` theo `limit + 1`.

---

## 4. Các luồng hoạt động chính (Workflows)

### 4.1. Luồng khởi động & Xác thực Offline
1. Hệ điều hành khởi chạy `AuthActivity` (theo `AndroidManifest.xml`), `AuthActivity` gọi `enableDarkEdgeToEdge()` và kiểm tra `UserRepository.isLoggedIn()`.
2. Nếu `SessionStore` đã có `userId > 0`, app mở thẳng `MainActivity` (`overridePendingTransition(0, 0)`).
3. Nếu chưa đăng nhập, `ManHinhDangNhap` phát animation xuất hiện lần lượt Hero → Thẻ form → Thẻ Room Database. Người dùng có thể Đăng nhập, Đăng ký hoặc bấm **"Đăng nhập mẫu tức thì (hocvien)"** (`AuthViewModel.quickDemoLogin()`).
4. `UserRepository` băm/kiểm tra PBKDF2 trên `Dispatchers.Default`, ghi vào `vocab_users.db`, lưu `userId` & `displayName` vào `SessionStore`, rồi chuyển sang `MainActivity` và hiển thị `InPhoneTopToast` chào mừng.

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant Auth as AuthActivity / AuthViewModel
    participant UserRepo as UserRepository
    participant Hash as PasswordHasher (PBKDF2)
    participant Sess as SessionStore
    participant Main as MainActivity

    User->>Auth: Nhấn "Đăng nhập" / "Tạo tài khoản" / "Mẫu tức thì"
    Auth->>Auth: Kiểm tra AuthValidation (username, password)
    Auth->>UserRepo: login() hoặc register()
    UserRepo->>Hash: verify() / hash() trên Dispatchers.Default
    Hash-->>UserRepo: Hợp lệ + passwordHash
    UserRepo->>Sess: save(userId, displayName)
    UserRepo-->>Auth: AuthResult.Success
    Auth->>Main: startActivity(MainActivity) (transition 0,0)
    Main->>Main: Hiện InPhoneTopToast "Chào mừng trở lại..."
```

### 4.2. Luồng quản lý từ vựng, Phân trang & Đồng bộ 4 Tab
1. `MainActivity` khởi tạo `VocabViewModel`, `QuizViewModel` và `FlashcardViewModel` cùng chia sẻ các Repository qua `AppContainer`.
2. Cả 3 luồng khởi tạo đều đi qua `WordRepository.seedIfEmpty()` (khóa bằng `Mutex`) nên dù mở app lần đầu chưa có dữ liệu, Room cũng chỉ nạp 50 từ mẫu đúng 1 lần và không màn hình nào bị rỗng.
3. Khi gõ vào ô tìm kiếm `"Tìm kiếm từ..."`, `VocabViewModel` trì hoãn 200ms rồi gọi `WordDao.getWordsPage()` theo trang 15 từ (`limit + 1`); khi cuộn gần cuối (`chiSoCuoi >= size - 5`), `LazyColumn` tự gọi `loadMore()`.
4. Khi bấm 4 tab trên `StyledBottomNav`, `AnimatedContent` chuyển ngay nội dung trong cùng `MainActivity`:
   - Mở `Kiểm tra` nếu tổng số từ vừa thay đổi và chưa chọn đáp án thì tự tạo bộ 5 câu mới.
   - Mở `Flashcard` nếu tổng số từ thay đổi thì tự `syncIfCountChanged()` đồng bộ thẻ.
5. Mọi thao tác **Đã học**, **Yêu thích**, **Lật Flashcard**, **Hoàn thành Quiz** đều gọi `ChallengeRepository.recordProgress()` để cộng điểm XP và tự cập nhật thanh Header (`VocabHeaderBar`) qua `Flow`.

### 4.3. Luồng phát âm (Edge TTS WebSocket → Cache MP3 → Android TextToSpeech)
1. Người dùng nhấn nút loa ở `WordItem`, `QuizTabContent` hoặc `FlashcardTabContent` → gọi `speechService.speak(word.english)`.
2. `VocabSpeechManager` gọi `EdgeTts.phatAm()` kiểm tra file `cacheDir/edge_tts/<sha256>.mp3`:
   - Nếu đã cache: phát trực tiếp bằng `MediaPlayer`.
   - Nếu chưa có: `EdgeTtsClient` tạo token `Sec-MS-GEC` từ `EdgeTtsDrm`, mở WebSocket tới Microsoft Edge TTS (timeout 15 giây), lưu `.tmp` → `.mp3` rồi phát.
   - Nếu lỗi mạng hoặc timeout: tự động fallback sang `SpeechEngine.get(appContext)` (`TextToSpeech` hệ thống) trên `Main` thread; nếu đang chuyển tab hoặc tắt app (`onStop`), `speechService.stop()` dừng phát ngay lập tức.
