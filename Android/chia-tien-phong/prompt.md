Tạo ứng dụng Android gốc tên "Chia Tiền Phòng", giúp sinh viên ở trọ chung ghi các khoản chi và biết cuối tháng ai phải trả ai bao nhiêu. Viết bằng Kotlin, Jetpack Compose, Material 3. Toàn bộ giao diện bằng tiếng Việt có dấu.

CHỨC NĂNG
1. Thanh điều hướng dưới có 3 mục: Khoản chi, Thành viên, Kết quả.
2. Thành viên: thêm, đổi tên, xóa. Tên bắt buộc, tối đa 30 ký tự, không trùng nhau (không phân biệt hoa thường). Không cho xóa người đã có trong khoản chi, phải báo rõ lý do.
3. Khoản chi: danh sách mới nhất ở trên, mỗi dòng gồm nội dung, số tiền dạng 150.000 đ, người trả, số người cùng chia, ngày dd/MM/yyyy. Trên cùng hiện tổng chi.
4. Nút "+" thêm khoản chi: nội dung (bắt buộc, tối đa 60 ký tự), số tiền (số nguyên từ 1.000 đến 100.000.000 đ), người trả, những người cùng chia (chọn nhiều, mặc định tất cả, ít nhất 1 người), ngày. Nhập sai thì báo lỗi ngay dưới ô đó và không lưu. Chưa đủ 2 thành viên thì hướng dẫn thêm thành viên trước.
5. Chạm vào khoản chi để sửa. Xóa phải hỏi xác nhận.
6. Kết quả: mỗi người đã trả bao nhiêu, phải chịu bao nhiêu, chênh lệch bao nhiêu (ghi chữ "Được nhận" hoặc "Cần trả", không chỉ dùng màu). Bên dưới là danh sách chuyển tiền gợi ý "A trả B 50.000 đ" với ít lượt chuyển. Có nút "Chia sẻ" gửi kết quả dạng chữ qua ứng dụng khác.
7. Nút "Bắt đầu tháng mới" xóa hết khoản chi, giữ thành viên, phải hỏi xác nhận.

CÁCH TÍNH
- Chia đều cho những người cùng chia. Tiền lẻ không chia hết thì cộng 1 đồng lần lượt cho những người đầu danh sách, để tổng các phần luôn đúng bằng số tiền gốc.
- Dùng số nguyên Long, không dùng số thực.

KỸ THUẬT
- Lưu bằng Room, tắt mở lại không mất dữ liệu. Kiến trúc MVVM: ViewModel, StateFlow, Repository.
- Chạy hoàn toàn offline. Không đăng nhập, không gọi API, không dùng Gemini API, không xin quyền Internet.
- minSdk 26. Hỗ trợ giao diện sáng và tối, tông màu chủ đạo xanh ngọc.
- Tách phần chia tiền và gợi ý chuyển tiền thành hàm thuần, có unit test cho: chia hết, chia lẻ (100.000 cho 3 người), người trả không cùng chia, tổng chênh lệch bằng 0, không còn ai nợ sau khi chuyển.
- Dự án phải mở và biên dịch được bằng Android Studio, có đủ Gradle wrapper.

TÀI LIỆU
Tạo README.md tiếng Việt gồm: tên ứng dụng, ý tưởng, chức năng chính, công nghệ, cách biên dịch, và mục "Tác giả" để trống họ tên, mã sinh viên, lớp cho tôi tự điền.
