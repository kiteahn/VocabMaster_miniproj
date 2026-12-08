> SUPERSEDED: VocabMaster_Final_Project_Plan.pdf is the current source of truth. This file is historical; PDF/OCR/NLP/SM-2 are outside the current MVP. See FINAL_PLAN_PROGRESS.md.

# VocabMaster - Ứng Dụng Học Tiếng Anh (Kotlin Android)

> Cập nhật triển khai: đã bổ sung các màn hình, điều hướng, quiz, chỉnh sửa thẻ,
> migration và bộ dữ liệu 5.000 collocation. Xem `README.md` và `REVIEW.md` để
> đối chiếu hành vi, kết quả kiểm thử và giới hạn dữ liệu thực tế. Môi trường
> hiện có Android SDK/JDK và có thể chạy build; ghi chú môi trường ở cuối
> kế hoạch dưới đây là thông tin của bản kế hoạch ban đầu.

Xây dựng ứng dụng Android bằng Kotlin với các tính năng: đọc PDF, trích xuất từ vựng, tự động nhận diện collocation, tạo flashcard tự động, và hệ thống ôn tập spaced repetition.

## Tổng Quan Kiến Trúc

```
┌─────────────────────────────────────────────┐
│              VocabMaster App                │
├─────────────────────────────────────────────┤
│  UI Layer (Jetpack Compose + Material 3)    │
│  ├─ HomeScreen                              │
│  ├─ PDFReaderScreen                         │
│  ├─ FlashcardScreen                         │
│  ├─ CollocationScreen                       │
│  ├─ QuizScreen                              │
│  └─ ProgressScreen                          │
├─────────────────────────────────────────────┤
│  ViewModel Layer                            │
│  ├─ HomeViewModel                           │
│  ├─ PDFViewModel                            │
│  ├─ FlashcardViewModel                      │
│  ├─ CollocationViewModel                    │
│  └─ QuizViewModel                           │
├─────────────────────────────────────────────┤
│  Domain / Use Cases                         │
│  ├─ ExtractTextFromPDF                      │
│  ├─ DetectCollocations                      │
│  ├─ GenerateFlashcards                      │
│  ├─ SpacedRepetitionEngine                  │
│  └─ ProgressTracker                         │
├─────────────────────────────────────────────┤
│  Data Layer                                 │
│  ├─ Room Database (Words, Flashcards, etc.) │
│  ├─ PDF Parser (iText / PdfBox Android)     │
│  └─ NLP Processor (Collocation Detection)   │
└─────────────────────────────────────────────┘
```

## Tính Năng Chính

### 1. 📄 Đọc & Trích Xuất PDF
- Import file PDF từ bộ nhớ thiết bị
- Trích xuất toàn bộ text content từ PDF
- Hiển thị nội dung PDF với khả năng highlight từ vựng
- Lưu lịch sử các tài liệu đã import

### 2. 🃏 Tự Động Tạo Flashcard
- Phân tích text để tìm từ vựng quan trọng
- Lọc theo tần suất, độ khó (dựa trên CEFR level)
- Tự động tạo flashcard với: từ vựng, phiên âm IPA, nghĩa, ví dụ trong context
- Cho phép chỉnh sửa và tùy chỉnh flashcard

### 3. 🔗 Nhận Diện Collocation Tự Động
- Phát hiện collocations phổ biến (verb + noun, adj + noun, adv + adj, etc.)
- Sử dụng database collocation có sẵn + thuật toán n-gram
- Highlight collocations trong text gốc
- Tạo flashcard riêng cho collocations

### 4. 📝 Hệ Thống Ôn Tập (Spaced Repetition)
- Thuật toán SM-2 cho việc lên lịch ôn tập
- Multiple quiz modes: Multiple choice, Typing, Matching
- Theo dõi tiến độ học tập

### 5. 📊 Dashboard & Thống Kê
- Thống kê số từ đã học, đang học
- Biểu đồ tiến độ theo ngày/tuần/tháng
- Streak tracking

## Tech Stack

| Thành phần | Công nghệ |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Database | Room |
| DI | Hilt (Dagger) |
| Navigation | Compose Navigation |
| PDF Parsing | iTextPDF / Tom Roush PdfBox-Android |
| NLP | Custom collocation detector + built-in dictionary |
| Async | Kotlin Coroutines + Flow |
| Image | Coil |

## Proposed Changes

### 1. Project Setup & Configuration

#### [NEW] `d:\Proj\VocabMaster\` - Android Project
- Tạo project Android mới với Gradle (Kotlin DSL)
- Cấu hình dependencies: Compose, Room, Hilt, Navigation, PDF library
- Setup build variants (debug/release)

---

### 2. Data Layer

#### [NEW] `data/local/entity/` - Room Entities
- `WordEntity` - Từ vựng (word, ipa, meaning, example, cefr_level, mastery_level)
- `FlashcardEntity` - Flashcard (front, back, word_id, next_review, interval, ease_factor)
- `CollocationEntity` - Collocation (phrase, type, meaning, example, source_doc)
- `DocumentEntity` - Tài liệu PDF đã import (name, path, import_date, word_count)
- `StudySessionEntity` - Phiên học (date, cards_reviewed, correct_count)

#### [NEW] `data/local/dao/` - Room DAOs
- `WordDao`, `FlashcardDao`, `CollocationDao`, `DocumentDao`, `StudySessionDao`

#### [NEW] `data/local/AppDatabase.kt` - Room Database

#### [NEW] `data/repository/` - Repository implementations

---

### 3. Domain Layer (Core Logic)

#### [NEW] `domain/nlp/PDFTextExtractor.kt`
- Sử dụng PdfBox-Android để đọc và trích xuất text từ PDF
- Xử lý encoding, format

#### [NEW] `domain/nlp/WordExtractor.kt`
- Tokenize text thành các từ riêng lẻ
- Lọc stop words, số, ký tự đặc biệt
- Tính tần suất xuất hiện
- Phân loại theo CEFR level (dựa trên built-in dictionary)

#### [NEW] `domain/nlp/CollocationDetector.kt`
- **Core feature**: Phát hiện collocations tự động
- Thuật toán:
  1. N-gram analysis (bigram, trigram)
  2. Pattern matching (verb+noun, adj+noun, adv+adj, verb+prep, etc.)
  3. Lookup trong built-in collocation database
  4. PMI (Pointwise Mutual Information) scoring
- Built-in collocation database (~5000 collocations phổ biến)

#### [NEW] `domain/spaced/SpacedRepetitionEngine.kt`
- Implement thuật toán SM-2
- Tính toán interval, ease factor, next review date

#### [NEW] `domain/usecase/` - Use Cases
- `ImportPDFUseCase`
- `ExtractVocabularyUseCase`
- `DetectCollocationUseCase`
- `GenerateFlashcardsUseCase`
- `ReviewFlashcardUseCase`
- `GetStudyStatsUseCase`

---

### 4. UI Layer (Jetpack Compose)

#### [NEW] `ui/theme/` - Material 3 Theme
- Color scheme (Dark/Light mode)
- Typography (Google Fonts)
- Custom shapes, animations

#### [NEW] `ui/screens/home/` - Home Screen
- Dashboard với thống kê nhanh
- Quick actions: Import PDF, Review Cards, Browse Collocations
- Daily streak, cards due for review

#### [NEW] `ui/screens/pdf/` - PDF Import & Reader
- File picker để chọn PDF
- Hiển thị extracted text
- Highlight từ vựng và collocations
- Button "Generate Flashcards" và "Detect Collocations"

#### [NEW] `ui/screens/flashcard/` - Flashcard Screen
- Flip card animation
- Swipe gestures (know / don't know)
- Progress indicator

#### [NEW] `ui/screens/collocation/` - Collocation Browser
- Danh sách collocations được phát hiện
- Filter theo type (verb+noun, adj+noun, etc.)
- Chi tiết collocation với ví dụ

#### [NEW] `ui/screens/quiz/` - Quiz Screen
- Multiple choice mode
- Fill-in-the-blank mode
- Kết quả và feedback

#### [NEW] `ui/screens/progress/` - Progress & Stats
- Biểu đồ tiến độ
- Streak calendar
- Word mastery breakdown

#### [NEW] `ui/navigation/` - Navigation
- Bottom navigation bar
- Screen routing

---

### 5. Dependency Injection

#### [NEW] `di/` - Hilt Modules
- `DatabaseModule` - Room database
- `RepositoryModule` - Repository bindings
- `UseCaseModule` - Use case providers

---

### 6. Resources

#### [NEW] `res/raw/` - Built-in Data
- `collocations.json` - Database ~5000 collocations phổ biến
- `cefr_wordlist.json` - Danh sách từ theo CEFR level
- `stop_words.json` - Stop words list

## Cấu Trúc Thư Mục

```
VocabMaster/
├── app/
│   └── src/main/
│       ├── java/com/vocabmaster/
│       │   ├── VocabMasterApp.kt
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   │   ├── local/
│       │   │   │   ├── AppDatabase.kt
│       │   │   │   ├── entity/
│       │   │   │   └── dao/
│       │   │   └── repository/
│       │   ├── domain/
│       │   │   ├── model/
│       │   │   ├── nlp/
│       │   │   ├── spaced/
│       │   │   └── usecase/
│       │   ├── di/
│       │   ├── ui/
│       │   │   ├── theme/
│       │   │   ├── components/
│       │   │   ├── screens/
│       │   │   │   ├── home/
│       │   │   │   ├── pdf/
│       │   │   │   ├── flashcard/
│       │   │   │   ├── collocation/
│       │   │   │   ├── quiz/
│       │   │   │   └── progress/
│       │   │   └── navigation/
│       │   └── util/
│       └── res/
│           ├── raw/
│           └── values/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/
```

## Verification Plan

### Build & Compile
- Project phải build thành công không lỗi
- Tất cả dependencies được resolve đúng

### Manual Verification
- Chạy app trên emulator
- Test import PDF → extract text → generate flashcards
- Test collocation detection
- Test flashcard review flow
- Test quiz modes

> [!IMPORTANT]
> **Lưu ý**: Do giới hạn của môi trường phát triển hiện tại (không có Android Studio / Android SDK trực tiếp), tôi sẽ tạo toàn bộ source code. Bạn cần mở project trong Android Studio để build và chạy.

> [!NOTE]
> **Collocation Detection**: Tính năng này sử dụng kết hợp:
> 1. **Built-in database** - ~5000 collocations phổ biến nhất
> 2. **Pattern matching** - Phát hiện theo các mẫu ngữ pháp (V+N, Adj+N, etc.)
> 3. **N-gram analysis** - Phân tích cụm từ xuất hiện cùng nhau với tần suất cao
> 
> Không cần API bên ngoài, hoạt động hoàn toàn offline.
