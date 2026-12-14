# HƯỚNG DẪN SỬ DỤNG VÀ TÀI LIỆU TÍCH HỢP HỆ THỐNG - NHANVIENAPP
**Dự án:** Hệ thống Quản Lý Mượn Trả Sách Thư Viện Lá Sách (Mô hình 3 Actor: Customer - Employee - Admin)

---

## 📌 PHẦN 1: TỔNG QUAN HỆ THỐNG & TÀI KHOẢN DÙNG THỬ

### 1.1. Giới thiệu
Ứng dụng **NhanVienApp** là cổng tác nghiệp dành cho **Nhân viên Quầy thư viện (Employee Actor)**. Ứng dụng giúp nhân viên thực hiện các tác vụ: cho thuê sách tại quầy, duyệt đơn online từ khách hàng, xác nhận giao sách, tiếp nhận trả sách, tính tiền phạt trễ/hỏng hóc, hoàn cọc và tra cứu hồ sơ khách hàng.

### 1.2. Danh sách Tài khoản Đăng nhập Mẫu (Khớp CSDL SQL Server `ThuVienLaSach`)
| Mã Nhân Viên (`UserId` / `StaffId`) | Mật Khẩu | Họ và Tên | Email Nội Bộ | Số Điện Thoại | Chi Nhánh & Ca Làm Việc |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`NV000001`** *(hoặc `NV001`)* | **`123456`** | Ngọc Quý | `ngocquy.nv@lasach.vn` | 0912 888 999 | Quầy 01 - Chi nhánh 1 |
| **`NV000002`** *(hoặc `NV002`)* | **`123456`** | Trần Văn Nam | `vannam.nv@lasach.vn` | 0905 123 456 | Quầy 02 - Chi nhánh 1 |
| **`NV000003`** *(hoặc `NV003`)* | **`123456`** | Lê Thị Mai | `thimai.nv@lasach.vn` | 0935 789 012 | Quầy 01 - Chi nhánh 2 |

---

## 🚀 PHẦN 2: HƯỚNG DẪN CHI TIẾT CÁC LUỒNG THAO TÁC TRÊN APP

### 2.1. Luồng Đăng Nhập, Đổi Mật Khẩu & Quên Mật Khẩu OTP
1. **Đăng nhập:** 
   * Nhập Mã nhân viên (VD: `NV000001`) và Mật khẩu (`123456`). 
   * Nếu nhập sai hoặc mã không tồn tại, hệ thống thông báo lỗi màu đỏ. 
   * Đăng nhập thành công sẽ tự động nạp đúng Họ tên, SĐT, Email và Chi nhánh của nhân viên đó lên Trang chủ và Hồ sơ.
2. **Đổi mật khẩu:** 
   * Bấm vào Avatar góc trên hoặc chọn nút Hồ sơ nhân viên -> Nhập Mật khẩu hiện tại (`123456`), Mật khẩu mới -> Bấm *"Cập nhật mật khẩu"* để lưu trực tiếp vào tài khoản.
3. **Quên mật khẩu OTP:** 
   * Tại màn Đăng nhập, bấm *"Quên mật khẩu?"* -> Nhập Email (`ngocquy.nv@lasach.vn`) -> Hệ thống kiểm tra Email và gửi mã OTP 6 số -> Nhập OTP xác thực -> Đặt mật khẩu mới.

### 2.2. Luồng Cho Thuê Sách Tại Quầy & Thu Tiền Cọc
1. Chọn tab **"Cho thuê tại quầy"** hoặc nút Thao tác nhanh tại Trang chủ.
2. Thanh tìm kiếm cố định ở trên (Sticky Header): gõ tên sách, tác giả hoặc mã vạch sách.
3. Tích chọn các cuốn sách khách muốn thuê -> Nhập Tên & SĐT Khách hàng -> Chọn Số ngày thuê (VD: 7 ngày).
4. Bấm **"Thanh toán"** -> Chuyển sang màn hình xác nhận bảng kê chi tiết thu tiền cọc và tiền thuê sách tại quầy.

### 2.3. Luồng Duyệt Đơn Online & Giao Sách Khách Hàng
1. Chọn tab **"Duyệt đơn online"**.
2. Thanh tìm kiếm cố định ở trên: tìm theo Mã đơn `#ON-...`, Tên khách hàng, SĐT hoặc Tên sách.
3. **Tab Chờ duyệt (`PENDING`):** Bấm xem chi tiết đơn -> Chọn **"Duyệt Đơn Online"** (chuyển sang `SAN_SANG` / `APPROVED`) hoặc **"Từ Chối Đơn"** (nhập lý do -> chuyển sang `DA_TU_CHOI` / `REJECTED`).
4. **Tab Sẵn sàng (`APPROVED`):** Khi khách tới quầy nhận sách -> Bấm **"Xem chi tiết & giao sách"** -> Bấm **"Xác nhận đã giao sách cho khách"** -> Đơn tự động chuyển sang trạng thái `DA_GIAO` (`ACTIVE` trong CSDL SQL), rời khỏi tab Sẵn sàng và chuyển sang nằm ở tab **"Đang thuê"**.

### 2.4. Luồng Trả Sách, Tính Phí Phạt & Hoàn Cọc
1. Chọn tab **"Trả sách & tính phạt"**.
2. Header + Thanh tìm kiếm + Các Tab bộ lọc (*Tất cả*, *Đến hạn hôm nay*, *Quá hạn*, *Đã xong*) luôn **cố định ở trên cùng (Sticky Top Bar)**.
3. Bấm chọn phiếu mượn của khách -> Chọn tình trạng sách thực tế (*Nguyên vẹn*, *Hỏng hóc phụ thu 15.000đ*, *Mất trang phụ thu 20.000đ*, *Trễ hạn 5.000đ/ngày*).
4. Hệ thống tự động tính số tiền hoàn cọc = Tiền cọc - Phí phạt. Bấm **"Xác nhận trả & hoàn cọc"** -> Chuyển phiếu mượn sang trạng thái `RETURNED` và ghi nhận vào Lịch sử giao dịch.

### 2.5. Luồng Tra Cứu Khách Hàng & Xem Chi Tiết Đơn Hàng
1. Mở màn hình **"Tra cứu khách hàng"**.
2. Nhập Tên, SĐT hoặc Mã khách hàng (`KH000001`...).
3. Bấm **"Xem Tất Cả Đơn"** -> Mở danh sách toàn bộ các đơn đặt online & phiếu mượn trả của khách hàng đó. 
4. Bấm vào bất kỳ đơn online nào trong danh sách để mở trực tiếp màn hình **Chi Tiết Đơn Thuê**.

---

## 🗄️ PHẦN 3: TÀI LIỆU KỸ THUẬT & TÍCH HỢP CSDL SQL SERVER `ThuVienLaSach`

### 3.1. Bảng Quy Chiếu Trạng Thái Đơn Hàng (`RentalOrders`)
| Trạng Thái Enum (App Android) | Mã Trạng Thái SQL Server (`Status`) | Nhãn Hiển Thị (UI) | Diễn Giải Chi Tiết |
| :--- | :--- | :--- | :--- |
| `OrderStatus.CHO_DUYET` | `'PENDING'` | Chờ duyệt | Đơn khách đặt qua App online, chờ nhân viên kiểm kho |
| `OrderStatus.SAN_SANG` | `'APPROVED'` | Sẵn sàng | Nhân viên đã duyệt đơn, sách sẵn sàng tại quầy |
| `OrderStatus.DA_GIAO` | `'ACTIVE'` | Đang thuê | Khách đã nhận sách, đơn đang trong thời gian mượn |
| `OrderStatus.DA_TU_CHOI` | `'REJECTED'` | Đã từ chối | Đơn bị nhân viên từ chối (do hết sách, lỗi cọc...) |
| `OrderStatus.HOAN_TAT` | `'RETURNED'` | Đã xong | Khách đã trả sách và hoàn tất thanh toán/hoàn cọc |
| `OrderStatus.QUA_HAN` | `'OVERDUE'` | Quá hạn | Đơn mượn đã vượt quá ngày hẹn trả |

### 3.2. Bảng Quy Chiếu Tình Trạng Sách khi Trả (`ReturnRecords`)
| Tình Trạng Enum (App Android) | Giá Trị CSDL SQL (`BookCondition`) | Phí Phụ Thu Tính Phạt |
| :--- | :--- | :--- |
| `0: Nguyên vẹn` | `'GOOD'` | 0 đ |
| `1: Hỏng hóc` | `'DAMAGED'` | 15.000 đ |
| `2: Mất trang / Mất sách` | `'LOST'` | 20.000 đ |

### 3.3. Hướng Dẫn Kết Nối CSDL SQL Server Khi Gộp 3 App
1. **Khởi tạo CSDL SQL Server:** Chạy file script SQL `ThuVienLaSach` trên SQL Server Management Studio (SSMS).
2. **Bật Backend Server API (Node.js / Express hoặc C# ASP.NET):** Server lắng nghe kết nối tại cổng port 3000.
3. **Cấu hình trên NhanVienApp:** 
   Trong file [`NhanVienRepository.kt`](file:///D:/NhanVienApp/app/src/main/java/vn/edu/ute/week08/nhanvienapp/NhanVienRepository.kt):
   ```kotlin
   var baseUrl: String = "http://10.0.2.2:3000" // Hoặc địa chỉ IP máy server của nhóm
   ```
4. Tất cả các màn hình giao diện UI Jetpack Compose đã được thiết kế chuẩn hoá 100%, sẵn sàng chạy chung với CSDL SQL Server mà **không cần chỉnh sửa giao diện nữa**.
