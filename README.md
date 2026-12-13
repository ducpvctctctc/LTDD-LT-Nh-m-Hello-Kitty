# THƯ VIỆN LÁ SÁCH — ANDROID + API + SQL SERVER + ẢNH SÁCH

Bản mở rộng **trực tiếp từ project Android Jetpack Compose/Kotlin của người dùng**.

## 1. Cấu trúc

```text
ThuVienLaSachKhachHang/
├── app/                 Android Kotlin Jetpack Compose
├── backend/
│   ├── server.js        Express + SQL Server + xác thực JWT
│   ├── .env.example     Mẫu cấu hình (không có mật khẩu thật)
│   └── scripts/         Tạo Admin và kiểm thử API
├── Database/
│   ├── 01_Tao_CSDL.sql             Tạo 19 bảng, mã KH/NV/AD tự tăng
│   ├── 02_Du_Lieu_Mau.sql          8 danh mục, 10 sách, 2 mã ưu đãi
│   └── 03_Quyen_Tai_Khoan_API.sql  Cấp quyền SQL login lasach_api
├── IMG/                 book-01.jpg đến book-10.jpg (tranh AI minh họa)
├── gradle/
├── gradlew.bat
└── README.md
```

## 2. Tạo SQL Server (SSMS)

**Nếu đã có database ThuVienLaSach chứa dữ liệu thật: PHẢI SAO LƯU trước; không chạy lại file 01 trên DB cũ.**

Trên một SQL Server chưa có database ThuVienLaSach, dùng SSMS và chạy:

1. `Database/01_Tao_CSDL.sql` — tạo CSDL, 19 bảng và stored procedure `DangKyKhachHang` / `TaoTaiKhoan`.
2. `Database/02_Du_Lieu_Mau.sql` — thêm danh mục, 10 sách có CoverUrl `/img/book-XX.jpg`, 2 mã `LASACH10`, `DOCSACH20`.
3. Nếu chưa có SQL Login `lasach_api`, tạo **SQL Server Authentication** account này trong SSMS (`Security > Logins > New Login`), mật khẩu mạnh do bạn tự chọn; bật SQL Server Authentication (Mixed Mode) và TCP/IP 1433 theo cấu hình của bạn.
4. `Database/03_Quyen_Tai_Khoan_API.sql` — **chỉ chạy với Database mới chưa có User `lasach_api`**, sau khi đã tạo SQL Login; cấp quyền đọc, ghi và EXECUTE stored procedure.

Các file không chứa tiền tố `dbo.`, không có truy vấn `SELECT` chỉ để xem kết quả, không tự xóa CSDL cũ.

**Trường hợp đã có `lasach_api` trong database:** bỏ qua file 03, kiểm tra login đã có quyền `db_datareader`, `db_datawriter`, và cấp riêng `GRANT EXECUTE ON OBJECT::DangKyKhachHang TO lasach_api;` và `GRANT EXECUTE ON OBJECT::TaoTaiKhoan TO lasach_api;` nếu thiếu.

## 3. Chạy Backend (Windows PowerShell hoặc CMD)

Mở PowerShell ở thư mục dự án, chạy:

```powershell
cd backend
Copy-Item .env.example .env
notepad .env
```

Điền mật khẩu SQL Server **chỉ trong `.env` trên máy bạn**. Thay `JWT_SECRET` bằng chuỗi ngẫu nhiên, tạo bằng:

```powershell
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

Tiếp theo:

```powershell
npm install
npm start
```

API ở `http://127.0.0.1:5088` (chỉ máy tính của bạn). Kiểm tra:

- `http://127.0.0.1:5088/` — server.
- `http://127.0.0.1:5088/api/books` — JSON 10 cuốn sách.
- `http://127.0.0.1:5088/img/book-01.jpg` — ảnh sách.
- `node scripts/smoke-test.js` — bài kiểm tra nhanh khi Backend đang chạy.

Thư mục ảnh mặc định là `ThuVienLaSachKhachHang/IMG`. Nếu bạn muốn dùng ảnh ở thư mục nhóm `D:\MonHoc\126LTLTDD\BaiTapNhom\IMG`, đặt `IMG_DIR=D:/MonHoc/126LTLTDD/BaiTapNhom/IMG` trong `.env` và sao chép ảnh vào đó.

## 4. Chạy Android Studio + Emulator

1. Android Studio: **Open** đúng thư mục `ThuVienLaSachKhachHang` có `settings.gradle.kts`.
2. Gradle Sync; chọn Emulator, giữ `npm start` đang chạy.
3. Mở cửa sổ PowerShell/CMD khác và chạy:

```bat
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" devices
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse tcp:5088 tcp:5088
```

*Hai lệnh dùng cú pháp CMD; trên PowerShell, thay `%LOCALAPPDATA%` bằng `$env:LOCALAPPDATA` và thêm toán tử `&` trước đường dẫn exe.*

4. `app/src/main/java/.../network/ApiService.kt` đã đặt `BASE_URL = "http://127.0.0.1:5088"` cho ADB Reverse.
5. Run **app**: Trang chủ hiển thị ngay dưới chế độ **Khách vãng lai**. Xem sách / gợi ý / chi tiết không cần đăng nhập; khi nhấn thuê sách / giỏ hàng / đơn thuê / tài khoản sẽ hiện màn hình đăng nhập. Đăng ký khách hàng mới; mã tự sinh `KH000001`, `KH000002`, ... .
6. Thử đăng nhập, xem sách/ảnh, thêm giỏ hàng, tạo đơn, xem đơn, yêu thích, tài khoản, đánh giá (sau khi được bàn giao), thông báo và hỗ trợ.
7. Mỗi lần khởi động lại Emulator có thể phải chạy lại `adb reverse`.

**Không dùng ADB Reverse:** trên Android Emulator thay BASE_URL thành `http://10.0.2.2:5088` và bảo đảm Backend lắng nghe ở interface phù hợp; cấu hình Firewall đúng, không mở cổng công khai cho mạng không tin cậy.

**Lưu ý:** HTTP cleartext được bật **chỉ ở bản debug** (`app/src/debug/AndroidManifest.xml`) để thử API nội bộ. Khi phát hành cần HTTPS, bảo vệ token, và cấu hình server an toàn.

## 5. Chức năng ứng dụng khách hàng

- Đăng ký, đăng nhập, xác thực JWT, lưu phiên, đăng xuất.
- Xem danh sách, tìm theo tên/tác giả/thể loại; lọc danh mục.
- Xem chi tiết sách, ảnh bìa AI, giá thuê, cọc, số lượng, đánh giá.
- Yêu thích / bỏ yêu thích, gợi ý sách được quan tâm.
- Thêm, sửa số lượng và xóa trong giỏ hàng.
- Tạo đơn thuê (1–30 ngày), nhập mã ưu đãi, chọn trả tại quầy/chuyển khoản **thủ công**, tính tiền thuê + tiền cọc và chiết khấu **ở Backend**.
- Xem lịch sử và chi tiết đơn thuê, hủy đơn còn `PENDING`.
- Xem thông báo, đánh dấu đã đọc; gửi yêu cầu hỗ trợ.
- Cập nhật hồ sơ, đổi mật khẩu; đánh giá sách đã thuê.

## 6. Cách duyệt đơn / luồng quản lý

Backend có API phân quyền **EMPLOYEE/ADMIN** cho duyệt/từ chối/bàn giao đơn, xác nhận thanh toán thủ công; nhân viên ghi nhận trả sách, Admin quản lý sách, tạo tài khoản nhân viên và xem thống kê. Bộ Android này là **ứng dụng KHÁCH HÀNG**, chưa có ứng dụng/màn hình Android dành riêng cho nhân viên hoặc Admin. Xem `backend/API.md`.

Để khởi tạo Admin đầu tiên (chỉ chạy một lần), có thể dùng `backend/scripts/create-admin.js` với biến môi trường `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` tạm thời. Không đưa mật khẩu vào Git.

## 7. Giới hạn & bảo vệ dữ liệu

- `PENDING`: mới gửi yêu cầu. Sách chỉ bị trừ tồn khi nhân viên **duyệt**; nhân viên cần kiểm tra đủ hàng.
- Phương thức `BANK_TRANSFER` chỉ ghi nhận phương thức dự kiến; **chưa tích hợp cổng thanh toán và không tự xác nhận nhận tiền**.
- Các bảng `PasswordResetCodes`, `AuditLogs` đã có trong SQL; chưa có dịch vụ email gửi OTP đặt lại mật khẩu hoặc hệ thống nhật ký đầy đủ.
- Ảnh trong IMG là **tranh minh họa AI**, không phải ảnh bìa chính thức của nhà xuất bản.
- `.env` và các khóa bí mật không được đóng gói. Không push `.env`, `node_modules`, `local.properties` hoặc file build lên Git.
- Chưa kiểm thử kết nối SQL Server thật hoặc build Android trên máy Windows của bạn trong môi trường tạo gói. Bạn cần chạy checklist trong `KIEM_THU.md`.

## 8. Chế độ Khách vãng lai (cập nhật)

- Mở app lần đầu sẽ đến **Trang chủ** kể cả khi chưa có tài khoản.
- Xem 10 sách, lọc/tìm kiếm, ảnh bìa, chi tiết sách, bình luận có sẵn và danh sách gợi ý là công khai.
- Đăng nhập/đăng ký chỉ cần khi thêm vào giỏ, đặt thuê, lưu sách yêu thích, gửi đánh giá và mở các mục riêng tư (đơn thuê / hồ sơ / thông báo / hỗ trợ).
- Sau khi đăng nhập hoặc đăng ký, app trở lại màn hình mong muốn (ví dụ chi tiết sách), và bạn có thể thực hiện thao tác thuê.
- Nút **Tiếp tục xem sách không cần đăng nhập** có trên cả hai màn hình đăng nhập và đăng ký.
- Đăng xuất trở về Trang chủ khách vãng lai.
- Không cần chạy lại SQL Server hay đổi Backend cho thay đổi này vì các API danh sách, chi tiết và gợi ý hiện đã công khai.
- Kiểm tra nhanh: mở app chưa có token → có 10 sách; mở chi tiết → xem được thông tin; nhấn “Đăng nhập để thuê sách” → màn hình đăng nhập; nhấn “Tiếp tục xem sách” → về chi tiết; đăng nhập → về chi tiết và thêm giỏ được.
