# THƯ VIỆN LÁ SÁCH – HƯỚNG DẪN CHẠY ỨNG DỤNG

**Mật khẩu chung của các tài khoản mẫu: `Duc2006`**

| Loại tài khoản | Email đăng nhập |
| --- | --- |
| Khách hàng (10 tài khoản) | `kh01@lasach.test` đến `kh10@lasach.test` |
| Nhân viên (5 tài khoản) | `nv01@lasach.test` đến `nv05@lasach.test` |
| Admin (2 tài khoản) | `ad01@lasach.test` đến `ad02@lasach.test` |

## 1. Database

1. Mở SQL Server Management Studio (SSMS) và kết nối vào SQL Server.
2. Mở thư mục `Database`, chạy lần lượt các file sau bằng F5:
   - `01_Tao_CSDL.sql`
   - `02_Du_Lieu_Mau.sql`
   - `03_Quyen_Tai_Khoan_API.sql`
   - `04_CapNhat_ThueTaiQuay.sql`

Nếu cài trên máy mới, cần bật SQL Server Authentication, TCP/IP (cổng 1433) và tạo SQL Login `lasach_api` trước khi chạy file 03.
## 2. Backend

1. Mở thư mục `backend`, chuột phải → Open in Terminal.
2. Nếu chạy lần đầu trên máy mới, cài Node.js, tạo `.env` từ `.env.example` (nếu chưa có), điền thông tin kết nối SQL Server và khóa JWT riêng. Cài thư viện bằng lệnh:

   ```powershell
   npm.cmd install
   ```

3. Khởi động Backend:

   ```powershell
   npm.cmd start
   ```

4. Giữ cửa sổ Terminal đang chạy. Có thể mở `http://127.0.0.1:5088/api/books` trên Chrome để kiểm tra xem có dữ liệu hay chưa.

## 3. Chạy ứng dụng trên máy tính

Mở Android Studio → File → Open và chọn thư mục ứng dụng cần chạy:

- `KhachHang`: ứng dụng khách hàng.
- `trangadmin`: ứng dụng quản trị.
- `NhanVienApp`: ứng dụng nhân viên.

Khởi động máy ảo Android. Mở Terminal trong Android Studio (PowerShell/ phím tắt aly+f12) và chạy lệnh:

& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:5088 tcp:5088


Sau đó nhấn Run và đăng nhập bằng tài khoản mẫu ở đầu file.

Chỉ cần chạy lệnh trên một lần cho cả ba ứng dụng trên cùng máy ảo. Nếu khởi động lại máy ảo hoặc bị mất kết nối thì chạy lại lệnh. Nếu SDK được cài ở vị trí khác, thay đường dẫn `adb.exe` tương ứng.

## 4. Cài ứng dụng lên điện thoại thật qua Wi-Fi (nếu cần)

1. Kết nối điện thoại và laptop vào cùng mạng Wi-Fi tin cậy hoặc dùng mạng phát từ điện thoại nếu hai thiết bị truy cập được nhau.
2. Trên laptop, vào Settings → Network & internet → Wi-Fi → chọn mạng đang kết nối → Network profile type → chọn **Private network**. Giữ Firewall bật; nếu chưa có quy tắc, cho phép TCP 5088 trên mạng Private, giới hạn mạng nội bộ.
3. Mở CMD, nhập `ipconfig` và lấy dòng IPv4 Address của Wi-Fi.
4. Trong `backend/.env`, đảm bảo `HOST=0.0.0.0`; nếu vừa thay đổi thì khởi động lại Backend.
5. Mở file cấu hình của ứng dụng cần cài và thay `127.0.0.1` bằng IPv4 vừa lấy. Giữ nguyên cổng 5088 và phần `/api/`.
| Ứng dụng | File cần sửa (tính từ thư mục gốc dự án) |
| --- | --- |
| Khách hàng | `KhachHang/app/src/main/java/com/thuvienlasach/khachhang/network/ApiService.kt` |
| Admin | `trangadmin/app/src/main/res/values/strings.xml` |
| Nhân viên | `NhanVienApp/app/src/main/java/vn/edu/ute/week08/nhanvienapp/NhanVienRepository.kt` |

6. Mở Chrome trên điện thoại, truy cập `http://192.168.88.115:5088/api/books` (thay IP_LAPTOP bằng IPv4 vừa lấy).
7. Trong Terminal Android Studio của ứng dụng cần cài, nhập:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

8. Lấy file `app/build/outputs/apk/debug/app-debug.apk`, chuyển sang điện thoại và cài đặt.

Khi dùng điện thoại qua Wi-Fi không cần ADB Reverse. Nếu đổi mạng làm IP laptop thay đổi thì sửa IP và build lại APK. Laptop, SQL Server và Backend phải hoạt động trong lúc sử dụng ứng dụng.

## 5. Những lần chạy sau

Chỉ cần bật SQL Server, mở thư mục `backend` chạy `npm.cmd start`, khởi động máy ảo và chạy lại lệnh ADB Reverse nếu cần. Không phải tạo lại CSDL.

