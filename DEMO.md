# Kịch bản demo — Học Từ Vựng (Mini Project)

1. Mở ứng dụng lần đầu → màn hình **Đăng nhập / Đăng ký**. Bấm **Đăng ký**, nhập tên đăng nhập (3–20 ký tự), tên hiển thị, mật khẩu (từ 6 ký tự) và xác nhận mật khẩu → **Tạo tài khoản**. Đăng nhập xong, màn hình chính hiển thị danh sách 50 từ mẫu (apple, book, home...), mỗi từ có phiên âm IPA ngay bên dưới; thẻ tiến độ "Đã học: 0 / Tổng số: 50 từ" kèm thanh tiến độ. Dưới cùng là thanh tab 4 mục: **Từ vựng**, **Kiểm tra**, **Flashcard**, **Tiến độ** (giống hệt bản thiết kế trên Google AI Studio).
2. Tìm kiếm và lọc: gõ `app` vào ô tìm kiếm → chỉ còn từ **apple**. Xóa ô tìm kiếm để xem lại toàn bộ. Bấm các chip lọc **Đã học / Chưa học / Yêu thích / Cấp A1 / Cấp A2** để lọc nhanh danh sách, bấm **Tất cả** để bỏ lọc. Mở Menu ⋮ → **Sắp xếp A-Z** để xem danh sách xếp theo bảng chữ cái, hoặc **Sắp xếp Z-A** để đảo ngược thứ tự. Danh sách hiện trước 15 từ, kéo xuống gần cuối sẽ tự nạp thêm 15 từ tiếp theo (cơ chế cuộn nạp thêm như Facebook) cho tới khi hiện dòng "Đã hiển thị tất cả 50 từ".
3. Thêm từ mới: nhấn nút **+** (hoặc Menu ⋮ → Thêm từ mới).
   - Thử nhấn **Lưu** khi chưa nhập gì → Toast "Vui lòng nhập đầy đủ thông tin".
   - Nhập đầy đủ 5 ô (ví dụ: `dog` – `/dɔːɡ/` – `con chó` – `The dog is running.` – `A1`) → nhấn Lưu → Toast "Đã thêm từ thành công", từ mới xuất hiện ở đầu danh sách.
4. Đánh dấu đã học và yêu thích: nhấn nút **Đã học** ở một từ → trạng thái đổi thành "Đã học", số đếm thống kê tăng lên. Nhấn ☆ ở góc phải của từ để đánh dấu yêu thích (☆ đổi thành ★), nhấn lại để bỏ. Bấm chip **Yêu thích** để lọc riêng các từ yêu thích, bấm chip **Tất cả** để quay lại danh sách đầy đủ.
5. Nghe phát âm: ở bất kỳ từ nào, nhấn nút **Nghe** → ứng dụng đọc to từ tiếng Anh đó bằng Edge TTS (giọng en-US-AriaNeural). Cần Internet ở lần nghe đầu; audio sau đó được cache trong máy. Nếu không có mạng, ứng dụng tự chuyển sang TextToSpeech của Android.
6. Chia sẻ và tra từ điển: nhấn **Chia sẻ** ở một từ → bảng chọn ứng dụng hiện ra để gửi nội dung từ (từ, phiên âm, nghĩa, ví dụ). Nhấn **Tra từ điển** → trình duyệt mở trang Cambridge Dictionary của đúng từ đó.
7. Sửa từ: nhấn **Sửa** → Dialog hiện thông tin cũ (gồm cả phiên âm) → sửa nghĩa hoặc phiên âm → Lưu → Toast "Đã cập nhật từ".
8. Xóa từ: nhấn **Xóa** → Dialog xác nhận → nhấn **Xóa** → từ biến mất và Snackbar hiện "Đã xóa từ ..." kèm nút **Hoàn tác** → nhấn Hoàn tác để khôi phục từ vừa xóa.
9. Menu ⋮ → **Giới thiệu**: xem hộp thoại giới thiệu ứng dụng.
10. Bài kiểm tra: bấm tab **Kiểm tra** ở thanh tab dưới cùng (hoặc Menu ⋮ → Làm bài kiểm tra) → chuyển sang màn hình QuizActivity.
    - Đầu màn hình có pill "Câu 1/5" và thanh tiến độ; thẻ câu hỏi ghi chiều hỏi ("TIẾNG ANH → TIẾNG VIỆT" hoặc ngược lại), câu Anh→Việt có thêm phiên âm và nút nghe phát âm.
    - 5 câu trắc nghiệm xen kẽ hai chiều: câu chẵn hỏi Anh→Việt ("Từ apple có nghĩa là gì?"), câu lẻ hỏi Việt→Anh ("quả táo là nghĩa của từ nào?").
    - 4 đáp án xếp lưới 2×2 có chữ cái A, B, C, D; chọn đáp án thì đáp án đúng tô xanh lá, đáp án sai đã chọn tô đỏ; nếu chọn sai sẽ hiện Toast "Sai rồi! Đáp án đúng: ..." (chọn đúng không hiện Toast).
    - Hết 5 câu → xem **Điểm** và **Xếp loại** (Giỏi / Khá / Trung bình / Yếu). Nhấn **Làm lại** để chơi lại, hoặc **Quay lại** về màn hình chính.
11. Ôn tập Flashcard: bấm tab **Flashcard** ở thanh tab dưới cùng (hoặc Menu ⋮ → Ôn tập Flashcard) → màn hình thẻ ghi nhớ.
    - Đầu màn hình có pill "Thẻ 1/50" và thanh tiến độ. Mặt trước của thẻ: chip cấp độ, chip "✓ Đã học" (nếu từ đã học), sao yêu thích bấm để bật/tắt, từ tiếng Anh + phiên âm ở giữa, nút **Phát âm** để nghe đọc từ.
    - Bấm vào thẻ (hoặc nút **Lật thẻ**) → mặt sau hiện "NGHĨA TIẾNG VIỆT" và "CÂU VÍ DỤ".
    - Nhấn **Từ tiếp theo** (nút indigo) hoặc link **< Quay lại từ trước** để chuyển thẻ (hết danh sách thì quay vòng lại), nhấn **Đánh dấu đã thuộc** để ghi nhận từ hiện tại là đã học (nút đổi thành "Đã thuộc" và bị khóa), **Quay lại** để về màn hình chính.
12. Tiến độ học tập: bấm tab **Tiến độ** → thẻ "Tỷ lệ hoàn thành" (số từ đã học/tổng số + % lớn màu indigo + thanh tiến độ), hàng 4 thẻ thống kê (Tổng số từ, Đã học, Chưa học, Yêu thích — mỗi thẻ có mô tả nhỏ), thẻ "Phân loại theo cấp độ (Level)" với tỷ lệ đã học riêng từng cấp (A1: x/35 từ, A2: x/15 từ), thẻ mẹo học từ, và nút **Khôi phục dữ liệu mẫu ban đầu** (hiện Dialog xác nhận → danh sách quay về đúng 50 từ mẫu, tiến độ học bị đặt lại).
13. Kiểm tra lưu trữ: đóng ứng dụng rồi mở lại → vẫn ở trạng thái đã đăng nhập (phiên lưu bằng SharedPreferences), danh sách từ, trạng thái Đã học và Yêu thích vẫn còn nguyên (dữ liệu lưu trong Room Database).
14. Xóa tất cả (chỉ làm khi cần reset demo): Menu ⋮ → **Xóa tất cả** → xác nhận Xóa → danh sách trống. Muốn có lại 50 từ mẫu: xóa dữ liệu ứng dụng trong Cài đặt Android rồi mở lại app (lần chạy đầu tiên sẽ thêm lại từ mẫu).
15. Đăng xuất: Menu ⋮ → **Đăng xuất** → xác nhận → quay về màn hình Đăng nhập. Đăng nhập lại bằng tài khoản cũ, dữ liệu từ vựng vẫn còn nguyên (dữ liệu dùng chung, không tách theo tài khoản).
