# VocabMaster — Final plan implementation

Source of truth: `VocabMaster_Final_Project_Plan.pdf` (10 pages). This replaces
`implementation_plan.md` wherever scope or workflow differs.

## Phase 0 — Audit

| Area | Initial status | Decision |
| --- | --- | --- |
| Kotlin / Compose / Hilt / Room | DONE | Reuse existing architecture and theme |
| Home / Words / Review / Phrases / Stats | PARTIAL | Adapt navigation and content to final workflow |
| Word catalogue | MISSING | Existing 84-word extraction dictionary is not the required 3,000-word seed |
| Learn / user_words / favorites | MISSING | Separate personal progress from dictionary data |
| Quiz | PARTIAL | Reuse visual patterns; replace SM-2 coupling with final Question Engine |
| Daily / Challenge / answer history | MISSING | Add transactional sessions and per-answer persistence |
| Wrong Words / Frequently Missed | MISSING | Derived from cumulative wrong_count; threshold 3 |
| Local-first Translation API | PARTIAL | Existing English dictionary service is not a translation workflow |
| Stats | PARTIAL | Use learned state and real quiz history |
| PDF / OCR / NLP / collocations / SM-2 | OUT OF MVP | Remove user-facing routes and import intent; preserve legacy data |

Baseline APK preserved at `.verification/baseline/app-before-final-plan.apk`.
Existing database is v5. Upgrade must preserve existing data; no destructive reset.

## Phase gates

- [x] 0. Baseline build/run and audit. Build passed; previous APK preserved; new app opens on emulator.
- [x] 1. Exactly 3,000 unique seed words, meanings, IPA, examples, source levels; startup import and filters.
- [x] 2. Detail → Learn → persistent personal vocabulary; learned/unlearned/favorite filters.
- [x] 3. Daily Quiz only from learned words; scoring, counters and answer history.
- [x] 4. Wrong Words, ≥3 Frequently Missed, weighted selection and Review Now.
- [x] 5. Challenge only from unlearned; correct adds, wrong never adds.
- [x] 6. Shared engine: Multiple Choice, Meaning → Word, Fill in the Blank.
- [x] 7. Local-first search, Translation API fallback, retry and Add → Learned.
- [ ] 8. Real stats/history/streak, accessible UI, final smoke test and APK.

Each gate will be updated only after implementation and relevant verification.

## Verification checkpoint — 17 September 2026

- Final MVP implementation for Phases 1–8 is complete.
- Final debug, AndroidTest, release, unit-test and lint build passed on JDK 17.
- 13/13 unit tests and 17/17 offline Android tests passed.
- Live UI demo passed (1/1): Learn → Daily → Wrong Words → Challenge → MyMemory
  moonlit → Add → another quiz → Stats. Log: `.verification/final-smoke-live-api.txt`.
- A reviewed activity sense correction was added after visual QA. The final APK
  includes a conditional seed update that preserves personal edits and progress.
  Its new Android regression test is awaiting the final emulator rerun.
- Lint: 0 errors, 64 warnings, 1 hint.
- Delivery APKs and checksums: `output/`. Release APK is unsigned.

Phase 8 remains open until the final regression rerun is confirmed. No device data
has been cleared to work around emulator issues.


## Bổ sung — Cài đặt ngôn ngữ (22/09/2026)

- Home có biểu tượng bánh răng để mở Cài đặt.
- Ngôn ngữ giao diện: Theo thiết bị / Tiếng Việt / English. Nếu danh sách ngôn ngữ của thiết bị không có Việt hoặc Anh, dùng tiếng Việt.
- Hướng dẫn bài tập: Theo ngôn ngữ giao diện / English. Lựa chọn này chỉ áp dụng cho lời hướng dẫn và nhãn nhập từ khi làm bài.
- Lựa chọn được lưu trong SharedPreferences và áp dụng ngay. Đổi ngôn ngữ không thay đổi câu hỏi, đáp án hoặc tiến độ đã lưu trong Room.
- Mô tả, nút và thông báo trong các màn hình MVP có bản Việt/Anh. Nội dung học vẫn là Anh–Việt; các tab Home, Words, Quiz, Search, Stats giữ tên hiện có.

Xem [sơ đồ cài đặt ngôn ngữ](docs/LANGUAGE_SETTINGS_DIAGRAM.html) và phần kiểm chứng bổ sung trong [REVIEW.md](REVIEW.md).


## Bổ sung — Hoàn tất kiểm chứng cấu hình build (23/09/2026)

- Đã xử lý tương thích Hilt/KSP và Room/KSP2; build trực tiếp bằng wrapper của repo với JDK 17.
- Debug, AndroidTest và release chưa ký build thành công; 18 unit test và 22 Android test offline đạt.
- Bài kiểm tra hồi quy cập nhật seed activity còn chờ ở mốc 17/09 đã đạt. Phần kiểm chứng còn chờ của Phase 8 đã hoàn tất.
- Đã cấu hình giữ bản dịch trong gói cài đặt khi đổi ngôn ngữ; không thêm dependency mới.
- Sơ đồ cài đặt ngôn ngữ đã được kiểm tra hiển thị và tương tác trên màn hình rộng/hẹp, sáng/tối.
- Chi tiết phiên bản, lint và log nằm ở phần bổ sung ngày 23/09 trong [REVIEW.md](REVIEW.md). Nội dung và kết quả cũ được giữ nguyên.


## Bổ sung — Kiểm chứng sau xử lý cảnh báo (26/09/2026)

- Đã xử lý chuỗi không dùng, cách viết số lượng, gợi ý KTX, API/annotation lỗi thời và cấu hình build cũ; khôi phục các bộ lint Navigation bằng bản vá 2.8.9.
- Lint giảm 74 → 30 cảnh báo, 0 lỗi. Debug, AndroidTest và release chưa ký build thành công; 18 unit test và 22 Android test offline đạt.
- 30 cảnh báo còn lại thuộc thông báo phiên bản/target SDK và mã phụ thuộc Bouncy Castle; phạm vi kiểm chứng và bằng chứng nằm ở phần bổ sung ngày 26/09 trong [REVIEW.md](REVIEW.md).


## Bổ sung — Hoàn tất sửa điều hướng và kiểm chứng phản hồi (28/09/2026)

- Chi tiết từ/Review, lịch sử và xác nhận kết thúc quiz không còn chặn thanh tab. Khi quay lại, trạng thái đang mở và tiến độ quiz được giữ.
- Thanh tab hoạt động khi thư viện đang tải/báo lỗi, khi API đang chạy và khi bàn phím đang hiện. `NavHost` được giữ; các liên kết tới tab chính dùng chung cách điều hướng.
- Lookup được hủy cùng HTTP khi rời Search; chặn gửi lặp lúc đang tải. Lọc từ chạy trên Default, đọc ghi nguồn chạy trên IO; giảm tính lại thống kê và thu thập trạng thái Search ngoài màn hình.
- Debug, AndroidTest và release chưa ký build đạt; 18/18 unit test và 31/31 Android test offline đạt; lint không có lỗi. Các bài hồi quy bao phủ chức năng học, Challenge, quiz, tìm từ, thống kê, ngôn ngữ và lưu trữ.
- Chưa có phép đo frame/jank đáng tin cậy trên thiết bị thật; không công bố tỷ lệ tăng tốc. Chi tiết nguyên nhân, phạm vi và log nằm ở phần bổ sung ngày 28/09 trong [REVIEW.md](REVIEW.md).

Phần này chỉ nối thêm kết quả; toàn bộ nội dung tài liệu và sơ đồ có trước đợt sửa được giữ nguyên từng byte.


## Bổ sung — Khôi phục hiển thị emulator (29/09/2026)

Đã xác nhận màn hình đen xuất hiện ở cả VocabMaster và Android Settings trên `Medium_Phone`. Cold Boot được người dùng cho phép đã khôi phục hiển thị; năm tab chính được kiểm tra lại thành công. Giữ nguyên APK và dữ liệu, không sửa mã hay build lại. Chi tiết và giới hạn kết luận nằm ở phần bổ sung ngày 29/09 trong [REVIEW.md](REVIEW.md).
