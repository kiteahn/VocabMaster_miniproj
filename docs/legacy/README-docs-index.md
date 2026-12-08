# Tài liệu VocabMaster / Lumen

- [Atlas kiến trúc và review repo](LUMEN_REPOSITORY_ATLAS.html): HTML độc lập, mở trực tiếp bằng trình duyệt, không cần cài thư viện hoặc mạng.
- [Bản thảo kế hoạch V1](V1_IMPLEMENTATION_PLAN_DRAFT.md): mục tiêu triển khai, không đại diện hoàn toàn cho trạng thái code hiện tại.
- [Tài liệu legacy](legacy/README-pre-final-plan.md): bối cảnh trước Final Plan.

## Nội dung atlas

Atlas được đối chiếu với source tại `a887e20` ngày 21/09/2026, gồm 15 sơ đồ và một mục review:

1. Bối cảnh và ranh giới hệ thống.
2. Kiến trúc và dependency MVP.
3. Điều hướng và chức năng.
4. Khởi động, seed và corrections.
5. Vòng đời từ, Learned, Favorite và Wrong Words.
6. Chọn từ và tạo ba loại câu hỏi.
7. Sequence tạo và trả lời Quiz.
8. Trạng thái phiên, resume và abandon.
9. Sequence tra cứu local-first và Add.
10. ERD MVP với khóa và cardinality.
11. ERD legacy, join tables và flashcards.
12. Migration v2→v6.
13. Dòng dữ liệu và công thức Stats.
14. Pipeline PDF/OCR/flashcard legacy.
15. Build, triển khai và bản đồ kiểm thử.
16. Nhận xét review, bằng chứng và giới hạn.

Mỗi mục có nguồn code tương ứng. Sơ đồ dùng SVG inline, có mô tả văn bản, mục lục, chế độ sáng/tối và nút in. Màn hình hẹp cuộn ngang từng sơ đồ; nội dung chính vẫn xuống dòng bình thường. Các cạnh và trường ít quan trọng được giản lược có ghi chú. Các tính năng dự kiến trong kế hoạch không được vẽ như tính năng đang chạy.

## Phạm vi kiểm chứng

- Review tĩnh các luồng MVP, entity/DAO, migration, DI, mã legacy liên quan và nội dung test.
- Kiểm tra trình duyệt ở 1440px và 390px, giao diện sáng/tối, chữ trong khung SVG, không tràn ngang toàn trang, mục lục và phần mở rộng.
- Không chạy lại build hay test Android trong lần cập nhật tài liệu này.
- Giữ nguyên `VOCABMASTER_DIAGRAMS.html` đã tồn tại trong workspace trước khi thực hiện yêu cầu.

Các nhận xét về cascade delete, index không unique và migration fixture là rủi ro thiết kế có điều kiện; không được trình bày như lỗi runtime đã tái hiện.


## Bổ sung ngày 22/09/2026

- [Cài đặt ngôn ngữ](LANGUAGE_SETTINGS_DIAGRAM.html): luồng lưu lựa chọn, phạm vi ngôn ngữ giao diện/hướng dẫn và ví dụ tương tác.
- Kết quả triển khai và kiểm chứng được nối thêm vào [FINAL_PLAN_PROGRESS.md](../FINAL_PLAN_PROGRESS.md) và [REVIEW.md](../REVIEW.md). Các sơ đồ cũ giữ nguyên bản trước thay đổi ngôn ngữ.
