# Review — Final MVP

Yêu cầu chính thức: `VocabMaster_Final_Project_Plan.pdf`. Báo cáo cũ được lưu
ở `docs/legacy/REVIEW-pre-final-plan.md`.

## Thay đổi chính

- Giữ Kotlin/Compose/Hilt/Room/MVVM. Migration v5→v6 bổ sung tiến độ cá nhân,
  phiên quiz, snapshot câu trả lời và phiên bản seed; bảo toàn dữ liệu cũ.
- Seed 3.000 từ duy nhất A1–C2 có nghĩa Việt, IPA và ví dụ. Nguồn và license
  được ghi trong `data/SEED_SOURCES.md` và màn hình About.
- Learn và Favorites độc lập. Daily chỉ hỏi từ đã học, ưu tiên tối đa 3 từ từng
  sai theo trọng số. Review giữ wrong_count tích lũy; Frequently Missed từ 3 lần.
- Challenge chỉ hỏi từ chưa học; đúng mới thêm Learned, sai chỉ lưu lịch sử quiz.
- Question Engine chung cho trắc nghiệm, nhập từ theo nghĩa và điền chữ.
  Chấm điểm bằng transaction, chống nộp lặp và tiếp tục phiên sau khi mở lại app.
- Search local trước, gọi MyMemory khi thiếu; loading/lỗi/retry, sửa nghĩa và
  Add vào Learned. Stats lấy dữ liệu Room, có lịch sử chi tiết từng câu.
- Navigation Home | Words | Quiz | Search | Stats; Review và About có nút quay lại.
  PDF/OCR/NLP/collocation/SM-2 không nằm trong luồng MVP hiện tại.
- UI có thẻ hành động, tìm kiếm/lọc, trạng thái rỗng/lỗi, phản hồi đúng/sai,
  xác nhận kết thúc quiz và nút tiếp tục phiên đang làm.

## Bằng chứng kiểm thử

Môi trường: JDK 17, Windows, emulator Android API 37.1.

| Kiểm tra | Kết quả đã xác minh |
| --- | --- |
| Unit tests | 13/13 đạt: 7 Question Engine và 6 hồi quy |
| Android offline | 17/17 đạt; `.verification/final-plan-tests.txt` |
| Seed | 3.000 mục duy nhất, đủ 6 level và trường bắt buộc |
| API thật trên host | MyMemory moonlit → ánh trăng, HTTP/API 200 |
| Demo UI với API thật | 1/1 đạt; `.verification/final-smoke-live-api.txt` |
| Build cuối | Debug, AndroidTest, Release, unit và lint thành công ngày 17/09; `.verification/final-build.txt` |

Android offline kiểm tra seed idempotent, Learn/Favorite, counter sai không bị
xóa khi trả lời đúng, Challenge, ba dạng câu hỏi, tiếp tục phiên, local/API giả lập,
lỗi/retry, đóng/mở database, migration và điều hướng.

Lint: 0 lỗi, 64 cảnh báo, 1 thông tin.

Đã sửa nghĩa chuyên ngành của activity sang nghĩa thông dụng. Cập nhật seed chỉ thay giá trị cũ khớp chính xác, giữ chỉnh sửa cá nhân và tiến độ. Bổ sung kiểm thử nâng cấp tương ứng.

## Giới hạn bàn giao

- Release APK chưa ký; debug APK để cài thử. Chưa phát hành lên store.
- Mới kiểm thử trên emulator nêu trên, chưa xác minh mọi phiên bản Android.
- Ví dụ và một phần IPA do nguồn dữ liệu sinh; chưa biên tập tay toàn bộ seed.
- API cần internet, có quota và chất lượng dịch phụ thuộc ngữ cảnh.
- Legacy source/dependencies còn để bảo toàn dữ liệu và hồi quy, làm APK lớn hơn.
- Lint còn cảnh báo phụ thuộc/tài nguyên cũ; build thành công không đồng nghĩa
  đã kiểm toán bảo mật toàn bộ dependency.



## Trạng thái kiểm chứng cuối

APK cuối ngày 17/09/2026 build thành công và chứa bản sửa activity.
13 unit test đạt trên bản cuối. 17 test Android offline và demo UI dùng API thật
đã đạt trước bản sửa dữ liệu nhỏ này. Test Android bổ sung kiểm tra cập nhật seed
đã biên dịch nhưng chưa có kết quả chạy: emulator nhiều lần đóng/ngắt kết nối khi
cài APK; máy cũng ghi nhận chỉ khoảng 730 MB RAM trống.
Không tính bài test mới là đã đạt. Phase 8 còn chờ lượt xác minh này trên thiết bị ổn định.

Chạy lại sau khi cài app-debug.apk và app-debug-androidTest.apk:

```powershell
adb shell am instrument -w -e class com.vocabmaster.FinalWorkflowTest com.vocabmaster.debug.test/androidx.test.runner.AndroidJUnitRunner
```



## Bổ sung — Review cài đặt ngôn ngữ (22/09/2026)

- Đã thêm cài đặt giao diện Việt/Anh/theo thiết bị và lựa chọn riêng cho hướng dẫn bài tập. Lựa chọn được lưu trong SharedPreferences; không đổi schema hoặc dữ liệu học trong Room.
- Mô tả Challenge, thao tác, lỗi và thống kê có bản Việt/Anh. Lỗi được lưu bằng mã tài nguyên để đổi ngôn ngữ cả khi đang hiển thị. Từ, nghĩa và câu ví dụ giữ nội dung Anh–Việt hiện có.
- Đã sửa điều hướng: bấm Home từ Cài đặt trở về trang chủ, không khôi phục lại màn Cài đặt trong ngăn xếp đã lưu.

| Kiểm tra bản bổ sung | Kết quả |
| --- | --- |
| Build kiểm chứng | Debug APK và AndroidTest APK thành công |
| Unit test | 18/18 đạt, gồm 4 bài về lựa chọn và fallback ngôn ngữ |
| Android API 37.1 | 14/14 đạt: LanguageSettingsTest, NavigationTest, FinalWorkflowTest |
| Lint | 0 lỗi, 65 cảnh báo, 1 thông tin |
| Tài nguyên | 169 khóa Việt/Anh khớp nhau, tham số định dạng tương ứng |
| Tài liệu | Nội dung cũ của 7 tài liệu giữ nguyên từng byte; chỉ nối thêm hoặc tạo file mới |

Kiểm thử Android xác nhận đổi giao diện ngay, giữ lựa chọn sau khi tạo lại Activity, đổi ngôn ngữ lỗi đang hiển thị, hướng dẫn Anh trong giao diện Việt và giữ nguyên phiên quiz/câu trả lời/tiến độ đã lưu. Lượt đầu bị Android dừng vì LOW_MEMORY; bảng trên dùng kết quả chạy lại sau khi sửa điều hướng. Log: `.verification/language-final-build.txt` và `.verification/language-final-android-tests.txt`.

Cấu hình build gốc hiện dừng ở lỗi Hilt/KSP “task class could not be found”. Kết quả trên dùng cấu hình kiểm chứng tạm trong `.verification/language-build-env`: JDK 17, Gradle 9.3.0, AGP 8.13.2, Kotlin 2.0.20, KSP 2.0.20-1.0.25. Không thay cấu hình build gốc; chưa xác minh release cho phần bổ sung này. APK mới nằm trong `app/build/outputs/apk/`, không phải bộ APK bàn giao cũ trong `output/`.

[Sơ đồ ngôn ngữ](docs/LANGUAGE_SETTINGS_DIAGRAM.html) bổ sung luồng lưu/áp dụng lựa chọn, phạm vi nội dung và ví dụ tương tác. Đã kiểm tra cấu trúc SVG và liên kết nguồn; chưa xác minh hiển thị trên trình duyệt vì công cụ preview không kết nối được.


## Bổ sung — Build từ repo và kiểm chứng sơ đồ (23/09/2026)

Phần này cập nhật trạng thái build và preview còn chờ ở phần bổ sung ngày 22/09.

- Hilt 2.52 → 2.59.2: xử lý lỗi tìm lớp task KSP cũ. [Hilt 2.59 hỗ trợ AGP 9](https://github.com/google/dagger/releases/tag/dagger-2.59); [2.59.2 bổ sung các bản sửa](https://github.com/google/dagger/releases/tag/dagger-2.59.2).
- Room 2.6.1 → 2.7.2: xử lý lỗi `unexpected jvm signature V` trong Room compiler khi dùng KSP2. [Dòng Room 2.7 hỗ trợ Kotlin 2 và KSP2](https://developer.android.com/jetpack/androidx/releases/room#2.7.0).
- Hai phiên bản được cập nhật trong `gradle/libs.versions.toml`; không thêm dependency mới. Giữ Gradle 9.5.0, AGP 9.3.2, Kotlin 2.2.10, KSP 2.3.6; không đổi DAO, database v6 hoặc migration.
- `app/build.gradle.kts` đặt `bundle.language.enableSplit = false` để lựa chọn ngôn ngữ trong app luôn có sẵn bản dịch, theo [hướng dẫn Android](https://developer.android.com/guide/app-bundle/configure-base#handling_language_changes). Lint không còn cảnh báo `AppBundleLocaleChanges`; chưa kiểm thử phân phối qua Google Play.

| Kiểm tra bằng cấu hình của repo, JDK 17 | Kết quả |
| --- | --- |
| Debug và AndroidTest APK | Build thành công |
| Release APK | Build thành công, chưa ký |
| Unit test | 18/18 đạt |
| Android offline, API 37 | 22/22 đạt, gồm ngôn ngữ, quiz, lưu trữ và migration |
| Lint debug | 0 errors, 74 warnings |

Các kết quả build chạy bằng `gradlew.bat` tại thư mục gốc, không dùng cấu hình tạm. Log: `.verification/root-build-final.txt`, `.verification/root-release-build.txt`, `.verification/root-packaging-final.txt`, `.verification/root-android-tests.txt`. Bộ Android gồm FinalWorkflowTest (9), LanguageSettingsTest (4), NavigationTest (1), PersistenceTest (8); bài kiểm tra sửa nghĩa activity và bảo toàn chỉnh sửa cá nhân đã đạt. Không chạy lại demo gọi MyMemory thật. APK mới nằm trong `app/build/outputs/apk/`; bộ APK cũ trong `output/` vẫn giữ nguyên.

Lint vẫn còn cảnh báo về dependency, tài nguyên và gợi ý mã nguồn; một số bộ lint của Navigation cũ không tương thích hoàn toàn với lint hiện tại. Kết quả 0 lỗi không có nghĩa đã xử lý toàn bộ cảnh báo.

Đã kiểm tra [sơ đồ ngôn ngữ](docs/LANGUAGE_SETTINGS_DIAGRAM.html) trên trình duyệt: màn hình rộng và chiều rộng 390 px, giao diện sáng/tối, ví dụ đổi ngôn ngữ độc lập. Nội dung trang không tràn ngang; sơ đồ và bảng cuộn trong khung riêng trên màn hình hẹp. Không ghi nhận lỗi console. File HTML giữ nguyên nội dung.


## Bổ sung — Xử lý cảnh báo build/lint (26/09/2026)

Lint giảm từ **74 xuống 30 cảnh báo**, vẫn **0 lỗi**. Đã bỏ 31 chuỗi không có nơi sử dụng và bản sao tiếng Anh; sửa 6 nhãn số lượng để dùng đúng cả khi số lượng là 1; dùng các hàm KTX có sẵn cho SharedPreferences và Bitmap. Annotation có đích `param` rõ ràng, icon MenuBook dùng AutoMirrored; bỏ lệnh đổi màu status bar đã lỗi thời vì Activity đã dùng edge-to-edge.

Navigation 2.8.1 → 2.8.9 giúp ba bộ lint của Navigation chạy lại, không còn `ObsoleteLintCustomCheck`. Build dùng Kotlin tích hợp của AGP và cấu hình mặc định hiện hành, bỏ plugin Kotlin Android cùng các cờ tương thích cũ; giữ Kotlin 2.2.10, Gradle 9.5.0, AGP 9.3.2 và Java 17. Không thêm dependency mới hoặc quy tắc ẩn cảnh báo. Tham khảo [hướng dẫn Kotlin tích hợp](https://developer.android.com/build/migrate-to-built-in-kotlin) và [lịch sử Navigation 2.8](https://developer.android.com/jetpack/androidx/releases/navigation#2.8.9).

| Kiểm chứng sau sửa | Kết quả |
| --- | --- |
| Debug, AndroidTest, release chưa ký | Build thành công bằng cấu hình repo |
| Unit test | 18/18 đạt |
| Android offline, API 37 | 22/22 đạt ngày 26/09; ngôn ngữ, điều hướng, quiz, lưu trữ và migration |
| Lint | 0 lỗi, 30 cảnh báo |
| Tài nguyên Việt/Anh | 169 khóa và tham số định dạng khớp nhau |

Log: `.verification/warnings-build.txt`, `.verification/warnings-android-tests.txt`; báo cáo lint: `app/build/reports/lint-results-debug.html`.

30 cảnh báo còn lại gồm:

- **26 thông báo phiên bản mới** cho SDK, công cụ build và thư viện. Chưa nâng hàng loạt chỉ để xóa thông báo; các phiên bản đang dùng đã qua lượt build/test trên.
- **1 OldTargetApi**: targetSdk vẫn là 35. Nâng targetSdk cần kiểm chứng các thay đổi hành vi Android, chưa thuộc đợt sửa này.
- **3 TrustAllX509TrustManager** trong tiện ích EST của Bouncy Castle 1.72, được kéo theo PDFBox. Đã đối chiếu bytecode và [mã nguồn JcaJceUtils](https://github.com/bcgit/bc-java/blob/r1rv72/pkix/src/main/java/org/bouncycastle/est/jcajce/JcaJceUtils.java): app không gọi các tiện ích này; NetworkModule dùng xác thực TLS mặc định của OkHttp. R8 liệt kê JcaJceUtils và hai lớp ẩn danh trong `app/build/outputs/mapping/release/usage.txt` là mã đã loại khỏi release. Cảnh báo dependency vẫn giữ nguyên; đây không phải xác nhận an toàn cho toàn bộ thư viện.

Build còn thông báo giữ nguyên hai thư viện native vì không strip được: `libandroidx.graphics.path.so`, `libmlkit_google_ocr_pipeline.so`. APK vẫn đóng gói thành công. Các tài liệu và sơ đồ có trước đợt này được giữ nguyên từng byte; phần này chỉ nối thêm kết quả.


## Bổ sung — Điều hướng và khả năng phản hồi (28/09/2026)

### Nguyên nhân và sửa đổi

| Vị trí / hàm | Nguyên nhân trong mã cũ | Sửa đổi đã kiểm chứng |
| --- | --- | --- |
| `CatalogueScreen`, `LearningStatsScreen`, `PracticeScreen` | `AlertDialog` tạo cửa sổ modal, chặn thao tác chạm vào thanh tab của Activity dù thanh tab vẫn nhìn thấy. | Dùng `FeatureDialog` trong phạm vi nội dung màn hình. Thanh tab nhận chạm; chi tiết từ, lịch sử và xác nhận kết thúc vẫn được giữ khi quay lại. Nội dung phía sau overlay được ẩn khỏi cây accessibility. |
| `VocabMasterNavigation` | Trạng thái tải/lỗi của thư viện vô hiệu hóa toàn bộ tab và thay thế `NavHost`. Liên kết trong màn hình và thanh tab dùng hai cách quản lý back stack khác nhau. | Giữ `NavHost`, giới hạn tải/lỗi vào nội dung phụ thuộc dữ liệu; dùng chung hàm `navigate`. Giữ lựa chọn tab cha khi khôi phục Review và đưa thanh tab lên trên bàn phím. |
| `SearchViewModel.lookup`, `MyMemoryTranslator.translate` | Rời Search chưa hủy yêu cầu; gửi lặp có thể khởi động lại lookup. HTTP đã chạy trên IO nhưng hủy coroutine chưa hủy `Call.execute()`. | Chặn gửi lặp khi đang tải; hủy lookup khi rời Search; dùng OkHttp callback và nối cancellation với `Call.cancel()`. Giữ truy vấn/kết quả và tác vụ lưu từ. |
| `CatalogueScreen`, `DataCreditsScreen`, Home/Stats | Lọc/sắp xếp từ và đọc file ghi nguồn chạy trong composition; thống kê và định dạng lịch sử bị tính lại khi đầu vào không đổi. | Lọc qua ViewModel trên `Dispatchers.Default`, đọc asset qua Repository trên IO, ghi nhớ kết quả theo đầu vào. Search chỉ thu thập trạng thái trong route Search. |

Các thay đổi đi theo luồng UI → ViewModel → Repository → Room/API. Room đã dùng suspend/Flow và transaction; seed đã có mutex và kiểm tra phiên bản, không cần đổi schema hoặc viết lại DAO. Không thêm dependency, không đổi cách chấm điểm, không thêm delay/reload hay tắt animation trong ứng dụng.

### Kiểm chứng

| Hạng mục | Kết quả |
| --- | --- |
| Debug và AndroidTest APK | PASS |
| Release chưa ký | PASS |
| Unit test | PASS — 18/18 |
| Lint debug | PASS — 0 lỗi |
| Android offline, API 37.1 | PASS — 31/31 |
| Chuyển tab khi mở chi tiết từ/Review, lịch sử, xác nhận kết thúc quiz | PASS — chạm thật vào cửa sổ, không chỉ gọi semantic click |
| Bàn phím trong Words/Search/quiz nhập từ | PASS — tab nhận chạm, giữ phiên quiz và nội dung đang nhập |
| API đang tải, hủy, gửi lặp, retry, timeout/lỗi | PASS — gồm hủy HTTP thật qua interceptor, dịch thành công, hết hạn mức và HTTP 503 |
| Database đang xử lý hoặc báo lỗi | PASS — kiểm tra bằng database riêng, không sửa dữ liệu người dùng |
| Đổi tab liên tục, tìm nhanh và cuộn Words | PASS — 24 lượt đổi tab cùng lọc và cuộn danh sách 3.000 từ |
| Hồi quy | PASS — Learn, Words, Quiz, Review, Challenge, Search, Stats, ngôn ngữ, lưu trữ và migration |

Bộ Android gồm 22 bài hồi quy có trước, 7 bài `NavigationResponsivenessTest` và 2 bài `TranslationCancellationTest`. Đã xem ảnh giao diện Home và chi tiết từ; overlay chỉ phủ nội dung, các nút và thanh tab hiển thị đầy đủ.

Log: `.verification/navigation-final-build.txt` (debug/test/unit/lint), `.verification/navigation-final-release-build.txt` (release), `.verification/navigation-final-android-retry.txt` (31 bài đạt). Lượt Android đầu bị hệ thống dừng vì `LOW_MEMORY` trước khi chạy bài nào; kết quả trong bảng là lượt chạy lại hoàn tất. Emulator kiểm thử dùng dữ liệu riêng.

Giới hạn: kiểm thử API dùng phản hồi kiểm soát, không gọi dịch vụ trực tiếp. Thời gian đổi tab trong log có cả thời gian chờ UI của bộ test, không phải số đo frame/jank; chưa có baseline đáng tin cậy hoặc phép đo trên điện thoại thật để công bố mức tăng tốc. Không kết luận đã loại bỏ mọi dạng lag.


## Bổ sung — Kiểm tra màn hình đen trên emulator (29/09/2026)

- Trên `Medium_Phone`, ảnh chụp VocabMaster và Android Settings đều đen, trong khi cây giao diện VocabMaster vẫn có nội dung. Không thấy crash mới của VocabMaster trong log đã kiểm tra.
- APK do Android Studio cài có SHA-256 khác bản debug bàn giao, nhưng toàn bộ DEX và `resources.arsc` trùng nhau. Khác biệt là cờ `testOnly` trong manifest và các thư viện native theo kiến trúc CPU; không phải bằng chứng mã ứng dụng bị cũ.
- Sau khi người dùng cho phép, đã Cold Boot bằng `-no-snapshot-load`, giữ nguyên APK, dữ liệu và cấu hình GPU. Android Settings và VocabMaster hiển thị bình thường trở lại. Đã chạm và xác nhận nội dung cùng tab được chọn ở Home, Words, Quiz, Search, Stats.
- Kết quả xác nhận khởi động nguội đã khôi phục hiển thị trong phiên này. Chưa tách riêng được nguyên nhân sâu hơn giữa trạng thái snapshot và bộ dựng hình/driver. Không sửa mã ứng dụng hoặc build APK mới cho hiện tượng này.

Bằng chứng trước/sau nằm trong `.verification/user-bug-current.png`, `user-bug-settings.png`, `user-bug-after-coldboot-app.png`, `user-bug-after-coldboot-settings.png` và `user-bug-after-coldboot-words.png`; log khởi động: `.verification/user-bug-cold-boot.txt`.
