# Chạy ứng dụng Nhân viên — Thư viện Lá Sách

## 1. Cập nhật dự án

Sao lưu `NhanVienApp/`, `backend/server.js` và `trangadmin/.../MainActivity.kt` hiện tại. Dừng Backend, sao lưu CSDL và chạy `Database/04_CapNhat_ThueTaiQuay.sql` bằng tài khoản quản trị SQL Server. Giải nén bản cập nhật vào thư mục gốc `ThuVienLaSach`. Không chạy lại SQL tạo CSDL hoặc dữ liệu mẫu, không thay `.env`, không tạo thêm Backend. Nếu đã tự sửa các file kể trên, đối chiếu trước khi ghi đè.

## 2. Chạy Backend

Mở Terminal tại thư mục `backend`, chạy `npm.cmd start`. Nếu đang chạy phiên bản cũ, dừng bằng Ctrl+C rồi chạy lại.

## 3. Chạy trên máy tính (Android Emulator)

Mở `NhanVienApp` bằng Android Studio. File cấu hình: `app/src/main/java/vn/edu/ute/week08/nhanvienapp/NhanVienRepository.kt`.

```kotlin
var baseUrl: String = "http://127.0.0.1:5088"
```

Khởi động máy ảo, sau đó chạy trong PowerShell (nếu đã có reverse trên cùng máy ảo thì không cần chạy lại):

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:5088 tcp:5088
```

Nhấn Run. Nếu khởi động lại máy ảo hoặc ADB, có thể cần chạy lại reverse. Không cần đổi mạng Private hay IP khi dùng cách này. Nếu có nhiều thiết bị, dùng `adb -s <serial> reverse tcp:5088 tcp:5088` với đúng serial từ `adb devices`.

## 4. Cài APK trên điện thoại thật

Chỉ khi chạy qua mạng nội bộ: dùng mạng riêng đáng tin cậy, chọn Windows Settings > Network & Internet > Wi-Fi > mạng đang kết nối > Private network. Lấy IPv4 laptop bằng `ipconfig`, thay `baseUrl` bằng `http://IP_LAPTOP:5088`. Điện thoại phải truy cập được laptop, Backend và SQL Server phải đang chạy. Giữ Firewall bật, chỉ cho phép cổng 5088 trên mạng nội bộ tin cậy nếu cần. Build APK từ Android Studio. Không cần ADB Reverse khi dùng IP LAN. HTTP chỉ dành cho môi trường phát triển nội bộ, triển khai thật cần HTTPS.

## 5. Đăng nhập và kiểm thử

Dùng email nhân viên đã tạo bằng file dữ liệu mẫu (ví dụ `nv01@lasach.test`) và mật khẩu kiểm thử đã thống nhất của nhóm. Không nhúng mật khẩu vào app hoặc đăng lên repo công khai. Chỉ EMPLOYEE được vào ứng dụng. Khi quên mật khẩu, liên hệ Admin đặt lại. Khi đổi mật khẩu, đăng nhập lại.

- Khách hàng đặt thuê, Nhân viên mở danh sách, duyệt hoặc từ chối. Sau khi thực nhận tiền và giao sách, xác nhận bàn giao. Không phải cổng thanh toán tự động.
- Thuê tại quầy: mặc định chọn khách vãng lai, nhập họ tên và SĐT (không cần tài khoản). Hoặc chọn khách đã đăng ký qua Tra cứu/nhập đúng mã KH. Chọn sách, số ngày thuê (1–30), xác nhận số tiền sau khi thực nhận tiền/giao sách. Mã nhân viên được Backend lấy từ phiên đăng nhập, không nhập thủ công. Chỉ một bản cho mỗi đầu sách trong đơn tại quầy. Nếu lỗi mạng sau lúc xác nhận, kiểm tra lịch sử/đơn đã có trước khi gửi lại.
- Trả sách: trả toàn bộ sách còn lại của đơn, chọn tình trạng chung. Phí trễ 5.000 đ/ngày, hỏng 15.000 đ, thiếu trang 20.000 đ (mỗi đơn, theo quy tắc UI gốc). Tiền hoàn trừ phí từ cọc đã thu; nếu phí vượt cọc, thu thêm chênh lệch. Chỉ xác nhận sau khi nhận sách và thực hiện thanh toán/hoàn cọc. Sách hỏng/thiếu trang chưa được cộng vào số lượng sẵn có. Chưa có luồng phục hồi tồn kho sau sửa chữa hoặc trả từng bản trong UI.
- Tra cứu KH, lịch sử giao dịch đã thanh toán, hồ sơ và đổi mật khẩu dùng dữ liệu thật. Email chỉnh qua Admin, không sửa trong màn hồ sơ. Danh sách tự cập nhật mỗi 15 giây; tối đa 200 đơn (ưu tiên đơn đang xử lý) và 500 giao dịch gần nhất.

## 6. Kiểm tra bản nâng cấp thuê tại quầy

- Kiểm tra khách vãng lai xuất hiện trong danh sách trả sách và giao dịch.
- Admin: Tổng quan → Đơn thuê tại quầy → nhập mã NV hoặc để trống. Hiển thị tối đa 200 đơn mới nhất theo bộ lọc. Đơn trước ngày nâng cấp được đánh dấu LEGACY, không tự suy đoán nhân viên tạo.
- Kiểm tra cú pháp Node.js và phân tích cú pháp Kotlin đã đạt; 10 kiểm tra ở mức hàm route với SQL mô phỏng. Chưa build APK hoặc chạy migration/kiểm thử trên SQL Server thật.
