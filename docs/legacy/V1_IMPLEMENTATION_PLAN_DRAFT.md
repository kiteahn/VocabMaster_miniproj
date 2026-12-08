# VocabMaster V1.0 — Bản thảo kế hoạch triển khai

**Trạng thái:** Draft 1  
**Phiên bản đích:** `1.0.0` (`versionCode = 1`)  
**Thời lượng dự kiến:** 10 ngày làm việc  
**Nguồn yêu cầu:** `VocabMaster_Final_Project_Plan.pdf`

## 1. Mục tiêu V1.0

Phát hành một ứng dụng Android học từ vựng Anh–Việt ổn định, có thể cài đặt
và kiểm chứng trên thiết bị thật. V1.0 phải hoàn thành trọn workflow:

`3.000 từ → Learn → Daily Quiz → Wrong Words → Review`

`Challenge → trả lời đúng → Learned`

`Search local → Translation API → Add → Quiz → Stats`

Sản phẩm cuối gồm signed APK để cài trực tiếp, signed AAB để đưa lên Google
Play, checksum, release notes, ảnh màn hình và báo cáo kiểm thử.

## 2. Phạm vi

### Bắt buộc trong V1.0

- Hoàn tất Phase 8 và chạy lại kiểm thử cập nhật seed trên môi trường ổn định.
- Giữ navigation: Home | Words | Quiz | Search | Stats.
- Giữ đầy đủ Learn, Favorites, Daily, Review, Challenge, ba dạng câu hỏi,
  local-first Search, quiz history, Stats và tiếp tục phiên đang làm.
- Kiểm định tự động toàn bộ 3.000 từ và kiểm tra thủ công 500 từ phổ biến nhất.
- Sửa dữ liệu bằng correction có version, không ghi đè chỉnh sửa cá nhân.
- Kiểm tra accessibility, font lớn, dark theme, xoay màn hình và process resume.
- Gỡ dependency runtime không còn thuộc MVP nếu migration và dữ liệu cũ vẫn an toàn.
- Tạo signed APK/AAB, cấu hình release và tài liệu bàn giao.

### Sau V1.0

- Phát âm Text-to-Speech.
- Adaptive Review hoặc SM-2.
- Nhắc học, mục tiêu ngày và onboarding mở rộng.
- Cloud sync, tài khoản, chia sẻ và leaderboard.
- PDF/OCR, NLP/collocation và tạo bộ từ từ tài liệu.

## 3. Hiện trạng đầu vào

| Hạng mục | Hiện trạng |
| --- | --- |
| Chức năng theo Final Plan | Đã triển khai Phase 1–8 |
| Unit test | 13/13 đạt trên build cuối |
| Android offline | 17/17 đạt trước correction cuối |
| Live UI/API smoke | 1/1 đạt trước correction cuối |
| Build | Debug, AndroidTest, release, unit và lint đạt |
| Lint | 0 lỗi, 64 cảnh báo, 1 hint |
| Release artifact | Có debug APK và release APK chưa ký |
| Release APK | Khoảng 51,5 MB |
| Điểm còn mở | Test correction mới chưa chạy xong do emulator thiếu tài nguyên |

## 4. Kế hoạch theo phase

### Phase V1-0 — Đóng băng baseline và môi trường

**Thời lượng:** 0,5 ngày

**Công việc**

- Tạo repository Git nội bộ nếu dự án chưa có version control.
- Lưu baseline hiện tại, checksum APK và kết quả test đã có.
- Chốt JDK 17, Gradle, Android SDK và cấu hình emulator/device matrix.
- Dành một thiết bị hoặc emulator ổn định cho instrumentation test.
- Không thay đổi schema hoặc workflow sau khi phase này đóng nếu chưa có lỗi chặn.

**Điều kiện hoàn thành**

- Có commit/tag baseline và hướng dẫn tái tạo môi trường.
- `assembleDebug`, `testDebugUnitTest` chạy lại được từ checkout sạch.

### Phase V1-1 — Hoàn tất functional gate

**Thời lượng:** 1 ngày

**Công việc**

- Chạy `FinalWorkflowTest`, gồm test correction của `activity`.
- Chạy lại 17 Android offline test trên APK cuối.
- Chạy live smoke test theo đúng thứ tự của Final Plan.
- Kiểm tra đóng/mở app giữa quiz, đổi tab, Back gesture và mất mạng khi Search.
- Xác nhận migration v5→v6 giữ từ, favorite, learned state và history.

**Điều kiện hoàn thành**

- Unit test, Android offline test và live smoke test đều đạt trên cùng commit.
- Không còn crash, ANR hoặc lỗi dữ liệu mức Critical/High.
- Phase 8 trong `FINAL_PLAN_PROGRESS.md` được đánh dấu hoàn tất.

### Phase V1-2 — Kiểm định dữ liệu 3.000 từ

**Thời lượng:** 2,5 ngày

**Công việc**

- Quét toàn bộ seed để tìm trùng headword, thiếu nghĩa/IPA/example/level,
  nghĩa quá dài, cross-reference, ký tự hỏng và ví dụ không chứa headword.
- Xếp hạng các mục có nguy cơ sai nghĩa: từ A1/A2 nhưng nghĩa chuyên ngành,
  nghĩa hiếm, nghĩa trùng headword hoặc ví dụ khác sense.
- Kiểm tra thủ công 500 từ phổ biến nhất, ghi reviewer và trạng thái review.
- Mọi thay đổi đi qua `seed_corrections.json` và script tái tạo seed.
- Kiểm thử upgrade để chỉ sửa giá trị seed cũ khớp chính xác.
- Cập nhật checksum và attribution sau khi seed thay đổi.

**Điều kiện hoàn thành**

- Đúng 3.000 headword duy nhất, đủ sáu level A1–C2.
- 100% mục có nghĩa, IPA, ví dụ và level hợp lệ.
- 500 từ phổ biến có trạng thái reviewed.
- Tái tạo seed hai lần cho cùng checksum.
- Learned, Favorites, counters, history và chỉnh sửa cá nhân được giữ nguyên.

### Phase V1-3 — UI/UX và accessibility pass

**Thời lượng:** 1,5 ngày

**Công việc**

- Kiểm tra TalkBack và thứ tự focus cho năm tab, dialog, quiz và history.
- Bổ sung content description cho action chỉ có icon.
- Kiểm tra touch target tối thiểu 48dp.
- Kiểm tra font scale 100%, 150% và 200%; không cắt chữ hoặc che nút chính.
- Kiểm tra light/dark theme, màn hình nhỏ và xoay dọc/ngang.
- Kiểm tra loading, empty, error, retry và offline trên mọi luồng chính.
- Giữ trạng thái tìm kiếm, filter và quiz khi Activity được tạo lại.

**Điều kiện hoàn thành**

- Người dùng hoàn thành workflow chính bằng TalkBack.
- Không có lỗi cắt chữ hoặc action không thể thao tác ở font 200%.
- Back navigation và state restoration hoạt động trên mọi màn hình.
- Ảnh nghiệm thu mới cho Home, Words, Quiz, Review, Search và Stats.

### Phase V1-4 — Dung lượng và hiệu năng

**Thời lượng:** 1,5 ngày

**Công việc**

- Dùng APK Analyzer xác định dependency lớn nhất.
- Loại PDFBox, OCR, NLP và asset legacy khỏi runtime khi không ảnh hưởng migration.
- Giữ lớp đọc/migration tối thiểu nếu database cũ còn cần chúng.
- Kiểm tra cold start, lần seed đầu, mở Words và cuộn danh sách 3.000 từ.
- Tạo Baseline Profile cho startup, Words và Quiz nếu thiết bị test ổn định.
- Kiểm tra R8/ProGuard đối với Room, Hilt, Gson DTO và Translation API.

**Điều kiện hoàn thành**

- Release APK không lớn hơn 40 MB; mục tiêu tốt là 30–35 MB.
- Không phát sinh lỗi migration hoặc deserialize trong minified release.
- App hiển thị loading nếu lần khởi động đầu vượt hai giây.
- Không có network hoặc database I/O chặn main thread trong luồng chính.

### Phase V1-5 — Release engineering và beta QA

**Thời lượng:** 2 ngày

**Công việc**

- Tạo release keystore, lưu ngoài repository và ghi quy trình backup.
- Cấu hình signing bằng environment/local properties không commit secret.
- Build signed APK và signed AAB.
- Kiểm thử API 26, một API trung gian và target/latest API khả dụng.
- Kiểm thử clean install, update từ bản cũ, offline/online và process death.
- Chạy lint, unit, instrumentation, smoke và kiểm tra dependency/license.
- Chạy Google Play pre-launch report khi có Play Console.
- Soạn privacy disclosure cho truy vấn gửi tới MyMemory.

**Điều kiện hoàn thành**

- Signed APK cài và update thành công.
- Signed AAB hợp lệ để upload Play Console.
- Không có blocker trong pre-launch/device matrix.
- Lint có 0 error; warning mới phải được giải thích hoặc sửa.

### Phase V1-6 — Nghiệm thu và bàn giao

**Thời lượng:** 1 ngày

**Công việc**

- Chạy checklist nghiệm thu cuối trên signed build.
- Đóng băng database schema, seed checksum và version metadata.
- Viết release notes, hướng dẫn cài, test report và danh sách giới hạn.
- Tạo checksum SHA-256 cho APK/AAB.
- Tag `v1.0.0` và lưu source snapshot.

**Điều kiện hoàn thành**

- Tất cả quality gate bên dưới đạt.
- Bộ bàn giao đầy đủ và tái tạo được từ source/tag đã chốt.

## 5. Quality gates

| Gate | Yêu cầu |
| --- | --- |
| G1 — Functional | Final Plan smoke flow đạt; không route chết hoặc placeholder |
| G2 — Persistence | Learn, Favorite, counters, session và history còn sau restart/update |
| G3 — Data | 3.000 từ hợp lệ; 500 từ phổ biến đã review; correction an toàn |
| G4 — UI/UX | TalkBack, font 200%, dark theme, Back và state restoration đạt |
| G5 — Compatibility | Đạt trên API 26, API trung gian và Android mới nhất khả dụng |
| G6 — Release | Signed APK/AAB, R8 đạt, checksum và license đầy đủ |
| G7 — Quality | 0 test failure, 0 lint error, không Critical/High issue |

## 6. Kịch bản nghiệm thu bắt buộc

1. Clean install và chờ seed 3.000 từ hoàn tất.
2. Học `apple`, `book`, `home`.
3. Daily Quiz chỉ lấy các từ đã học; cố ý trả lời sai một câu.
4. Mở Wrong Words và xác nhận counter tăng.
5. Trả lời đúng Challenge và xác nhận từ mới chuyển sang Learned.
6. Trả lời sai Challenge và xác nhận không tạo `user_word`.
7. Search một từ local rồi search từ mới qua MyMemory.
8. Sửa nghĩa dịch, Add và xác nhận từ có trong Learned.
9. Mở quiz mới và xác nhận từ vừa thêm thuộc nguồn câu hỏi.
10. Đóng/mở app giữa quiz và tiếp tục đúng câu đang làm.
11. Mở Stats và đối chiếu score, correct/wrong, streak và answer details.
12. Update từ database v5 và xác nhận dữ liệu cũ được giữ nguyên.

## 7. Lịch triển khai đề xuất

| Ngày | Kết quả cần có |
| --- | --- |
| 1 | Baseline, môi trường và functional gate |
| 2–4 | Kiểm định 3.000 từ và review 500 từ phổ biến |
| 5 | Accessibility và UI state |
| 6 | Dung lượng, dependency và hiệu năng |
| 7–8 | Signed build và device matrix |
| 9 | Full regression và pre-launch report |
| 10 | Nghiệm thu, tài liệu, checksum và tag V1.0.0 |

Nếu review 500 từ phát hiện tỷ lệ lỗi cao, dừng release và mở rộng kiểm tra sang
toàn bộ level liên quan. Không giảm số lượng review để giữ lịch phát hành.

## 8. Rủi ro và cách xử lý

| Rủi ro | Ảnh hưởng | Cách xử lý |
| --- | --- | --- |
| Emulator thiếu RAM/ngắt ADB | Không tin cậy kết quả test | Dùng thiết bị thật hoặc máy test riêng; lưu log từng run |
| Seed còn sai sense | Giảm niềm tin người học | Review top 500, risk scan và correction có version |
| MyMemory lỗi/quota | Search online gián đoạn | Timeout, retry, local cache, editable result và thông báo rõ |
| Loại dependency legacy làm hỏng update | Mất dữ liệu cũ | Test migration từ DB fixture trước khi gỡ dependency |
| Keystore bị mất | Không thể cập nhật app | Backup mã hóa ở hai vị trí và ghi người chịu trách nhiệm |
| APK lớn | Tăng chi phí cài đặt | Dependency audit, R8, AAB và ngưỡng release 40 MB |

## 9. Bộ bàn giao V1.0

- `VocabMaster-1.0.0-release.apk` đã ký.
- `VocabMaster-1.0.0.aab` đã ký.
- SHA-256 cho mọi artifact.
- Source code tại tag `v1.0.0`.
- Báo cáo unit, instrumentation, smoke, lint và device matrix.
- Báo cáo kiểm định seed và danh sách correction.
- Release notes, privacy disclosure, attribution và hướng dẫn cài đặt.
- Sáu ảnh màn hình nghiệm thu và kịch bản demo.

## 10. Definition of Done

V1.0 hoàn tất khi toàn bộ quality gate đạt trên cùng source tag và signed build;
workflow của Final Plan chạy trọn vẹn; dữ liệu update được bảo toàn; không còn
blocker; artifact, checksum và tài liệu bàn giao đã được tạo.

