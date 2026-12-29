# Nhật ký thực hiện: ứng dụng Chia Tiền Phòng

- Họ tên: Nguyễn Xuân Hiếu
- Mã sinh viên: K235480106027
- Lớp: K59KTP.K01

Bài có dùng AI: Claude hỗ trợ viết prompt, chạy thử, chỉnh cấu hình và soạn nhật ký; Google AI Studio sinh mã nguồn. Bước 1 và 2 được làm trên máy và tài khoản AI Studio của một bạn cùng lớp.

## Bước 1. Xây dựng prompt

**Ý tưởng:** ở trọ chung, mỗi người ứng tiền một khoản (điện, nước, đồ ăn) nên cuối tháng khó tính ai nợ ai. Ứng dụng ghi lại từng khoản rồi gợi ý chuyển tiền.

**Yêu cầu đặt ra:** chạy offline, giao diện tiếng Việt, chọn được người trả và người cùng chia, tính bằng số nguyên để không lệch đồng nào, lưu dữ liệu trên máy.

<img src="images/01-y-tuong-prompt.png" width="600">

Prompt cuối cùng:

```text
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
```

## Bước 2. Sinh mã nguồn bằng Google AI Studio

Dán prompt vào AI Studio với tùy chọn "Build an Android app". Lúc gửi, trang báo "Failed to save app: permission denied" vài lần; tải lại trang rồi gửi lại thì được.

Sau 8 phút 19 giây, AI Studio báo biên dịch thành công và 12 unit test đều đạt.

<img src="images/02-aistudio-sinh-code.png" width="600">

Mã nguồn và README.md xem được trong thẻ Code.

<img src="images/02b-aistudio-ma-nguon.png" width="600">

Chạy thử trên máy ảo của AI Studio với ba thành viên An, Binh, Chi:

- Bấm "Lưu" khi để trống: ứng dụng báo lỗi dưới ô nội dung và ô số tiền, không lưu. Nhập 500 đ cũng bị báo sai khoảng. Thêm thành viên "an" khi đã có "An" thì bị báo trùng tên.

<img src="images/02c-bao-loi-o-bat-buoc.png" width="300">

- Thêm hai khoản: tiền điện 100.000 đ do An trả, chia 3 người; tiền nước 60.000 đ do Binh trả, chỉ chia cho An và Chi.

<img src="images/02d-danh-sach-khoan-chi.png" width="300">

- Kết quả khớp với tính tay: An được nhận 36.666 đ, Binh được nhận 26.667 đ, Chi cần trả 63.333 đ. Ứng dụng gợi ý 2 lượt chuyển.

<img src="images/02e-ket-qua-chia-tien.png" width="300">

- Xóa An khi An đang có trong khoản chi: ứng dụng chặn và nêu lý do.

<img src="images/02f-chan-xoa-thanh-vien.png" width="300">

- Sửa tiền nước thành 80.000 đ: tổng cập nhật đúng. Xóa khoản chi và "Bắt đầu tháng mới" đều hỏi xác nhận trước.

### Chỉnh sửa sau khi tải mã về

- Bản tải về không có `debug.keystore` nên sửa `app/build.gradle.kts` để dùng khóa debug mặc định của máy.
- Bổ sung `gradlew.bat` để biên dịch được trên Windows.
- Test mẫu Robolectric giả lập Android 36 cần Java 21, hạ xuống Android 35 để chạy được với Java 17.

### Push lên GitHub

(CHƯA LÀM: ghi link repo và thêm ảnh `images/03-push-github.png`)

## Bước 3. Biên dịch bằng Android Studio

(CHƯA LÀM: thêm ảnh `images/04-android-studio-build.png`)

## Bước 4. Chạy thử ứng dụng

(CHƯA LÀM: thêm ảnh `images/05-app-chay-tren-dien-thoai.png`)
