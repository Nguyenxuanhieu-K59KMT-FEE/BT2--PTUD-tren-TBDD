# Chia Tiền Phòng

Ứng dụng Android gốc (offline 100%) giúp sinh viên ở trọ chung ghi lại các khoản chi tiêu hằng ngày và tự động tính toán cuối tháng ai phải trả ai bao nhiêu một cách công bằng, chính xác đến từng đồng.

## Ý tưởng

Khi nhiều sinh viên sống chung phòng trọ, các khoản tiền điện, nước, internet, gạo, nước uống, đồ dùng chung thường do nhiều người ứng ra trả vào những ngày khác nhau. Cuối tháng việc cộng sổ thủ công dễ sai sót và mất thời gian.

**Chia Tiền Phòng** được xây dựng để:
- Ghi chép nhanh mọi khoản chi trực tiếp trên điện thoại, **không cần Internet, không cần đăng nhập**.
- Chia đều bằng **số nguyên `Long`** (tuyệt đối không dùng số thực) để tránh sai số làm tròn.
- Tối ưu số lượt chuyển tiền cuối tháng và hỗ trợ chia sẻ kết quả dạng chữ qua Zalo, Messenger, SMS,...

## Chức năng chính

1. **Thanh điều hướng 3 mục**: `Khoản chi`, `Thành viên`, `Kết quả` (tự động chuyển sang thanh điều hướng dọc `NavigationRail` trên màn hình rộng/máy tính bảng).
2. **Quản lý thành viên**:
   - Thêm, đổi tên, xóa thành viên.
   - Ràng buộc tên bắt buộc, tối đa 30 ký tự, không trùng nhau (không phân biệt chữ hoa/thường theo tiếng Việt).
   - Chặn xóa thành viên đang có mặt trong khoản chi (là người trả hoặc người cùng chia) và hiển thị rõ lý do.
3. **Quản lý khoản chi**:
   - Hiển thị tổng chi tháng này nổi bật ở trên cùng, kèm số khoản chi, số thành viên và mức trung bình mỗi người.
   - Danh sách sắp xếp mới nhất ở trên: nội dung, số tiền dạng `150.000 đ`, người trả, số người cùng chia và ngày `dd/MM/yyyy`.
   - Thêm khoản chi qua nút `+`: kiểm tra nội dung (bắt buộc, tối đa 60 ký tự), số tiền (`1.000` – `100.000.000 đ`), người trả, danh sách người cùng chia (mặc định chọn tất cả, tối thiểu 1 người) và ngày chi. Báo lỗi ngay dưới từng ô nếu nhập sai.
   - Hướng dẫn thêm thành viên trước khi chưa đủ 2 người.
   - Chạm vào khoản chi để chỉnh sửa; xóa khoản chi luôn hỏi xác nhận.
   - Xem trước số tiền từng người phải chịu và ghi chú xử lý tiền lẻ ngay trong biểu mẫu.
4. **Kết quả & gợi ý chuyển tiền**:
   - Tổng kết từng người: **Đã trả**, **Phải chịu**, **Chênh lệch** kèm nhãn chữ rõ ràng (`Được nhận`, `Cần trả`, `Hòa`) thay vì chỉ phân biệt bằng màu sắc.
   - Gợi ý chuyển tiền dạng `A trả B 50.000 đ` với ít lượt chuyển (ưu tiên ghép cặp đối ứng chính xác trước, sau đó ghép tham lam người nợ lớn nhất với người nhận lớn nhất).
   - Nút **Chia sẻ** gửi toàn bộ kết quả dạng chữ qua ứng dụng khác.
5. **Bắt đầu tháng mới**: Xóa toàn bộ khoản chi nhưng giữ nguyên danh sách thành viên (luôn có hộp thoại xác nhận).

## Cách tính tiền

- Mọi phép tính sử dụng kiểu số nguyên `Long`.
- Với mỗi khoản chi có số tiền $S$ chia cho $n$ người (giữ nguyên thứ tự danh sách):
  - Phần cơ bản: $\text{base} = S \div n$
  - Tiền lẻ còn dư: $r = S \bmod n$
  - $r$ người đầu danh sách được cộng thêm `1 đ` để tổng các phần luôn **đúng bằng $S$**.
- Chênh lệch mỗi người = `Đã trả − Phải chịu`. Tổng chênh lệch của cả phòng luôn bằng `0 đ`.

## Công nghệ sử dụng

- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose, Material 3 (hỗ trợ giao diện Sáng & Tối, tông màu chủ đạo xanh ngọc, font chữ `Be Vietnam Pro`)
- **Kiến trúc**: MVVM (`ViewModel`, `StateFlow`, `Repository`) + tách riêng tầng hàm thuần (`domain/`)
- **Lưu trữ offline**: Room Database (SQLite, xử lý bất đồng bộ bằng Kotlin Coroutines & Flow, tạo mã bằng KSP)
- **Kiểm thử**: JUnit 4 (unit test cho chia tiền, chia lẻ `100.000 đ / 3`, người trả không cùng chia, tổng chênh lệch bằng `0`, không còn ai nợ sau khi chuyển, định dạng tiền tệ và kiểm tra dữ liệu đầu vào)
- **Phiên bản Android hỗ trợ**: `minSdk 26` (Android 8.0+)
- **Quyền ứng dụng**: Không xin quyền Internet, không gọi API, không đăng nhập.

## Cách biên dịch

### Mở bằng Android Studio
1. Mở **Android Studio** (bản hỗ trợ AGP 9.x).
2. Chọn **Open** và trỏ tới thư mục gốc của dự án.
3. Chờ Gradle đồng bộ (Gradle Wrapper đã đi kèm sẵn trong dự án).
4. Chọn thiết bị ảo hoặc điện thoại thật chạy Android 8.0+ (`API 26+`) rồi nhấn **Run**.

### Biên dịch và chạy kiểm thử bằng dòng lệnh
```bash
# Chạy unit test
./gradlew :app:testDebugUnitTest

# Biên dịch APK debug
./gradlew :app:assembleDebug
```
Trên Windows, thay `./gradlew` bằng `gradlew.bat`.

File APK sau khi biên dịch nằm tại:
`app/build/outputs/apk/debug/app-debug.apk`

## Tác giả

- **Họ tên:** Nguyễn Xuân Hiếu
- **Mã sinh viên:** K235480106027
- **Lớp:** K59KTP.K01
