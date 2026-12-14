# API Admin – Thư viện Lá Sách (V2 – quản lý tài khoản)

Admin Android sử dụng backend Node.js chung của dự án ThuVienLaSach. Không kết nối trực tiếp SQL Server.

Địa chỉ debug mặc định: `http://127.0.0.1:5088/api/` (ADB reverse). Sửa `app/src/main/res/values/strings.xml` nếu dùng IP Wi-Fi laptop. Bản release chỉ cho phép HTTPS. Mọi API quản trị yêu cầu JWT và tài khoản ADMIN đang hoạt động.

| Method | Path (sau `/api/`) | Nội dung |
|---|---|---|
| POST | auth/login | email, password → success, token, user (userId, role, ...) |
| GET | admin/workspace | books, categories, people, summary, revenue |
| POST | admin/books | Thêm sách |
| PUT | admin/books/{id} | Sửa đầy đủ thông tin sách |
| DELETE | admin/books/{id} | Ẩn sách, giữ lịch sử |
| POST | admin/people | Tạo CUSTOMER hoặc EMPLOYEE |
| PUT | admin/people/{id} | Cập nhật hồ sơ và thông tin tài khoản |
| DELETE | admin/people/{id} | Khóa tài khoản KH/NV (tương thích cũ) |
| PUT | admin/people/{id}/status | `{"isActive":true/false}` – mở/khóa KH/NV |
| PUT | admin/people/{id}/password | `{"newPassword":"..."}` – đặt lại mật khẩu KH/NV |
| PUT | me/password | `{"oldPassword":"...","newPassword":"..."}` – đổi mật khẩu bản thân |

Các lệnh quản trị gửi `Authorization: Bearer <token>`. Lỗi API có `success:false,message`; app hiển thị lỗi, không báo thành công giả. API cũ PATCH admin/books/{id} và các API khách hàng giữ lại. Tài khoản ADMIN không được tạo qua màn hình quản lý KH/NV.

Payload sách: `title`, `author`, `categoryId`, `rentalPricePerDay`, `depositAmount`, `totalQuantity`, `coverUrl`, `description`. Ảnh bìa chỉ nhận URL tương đối `/img/tên-ảnh.jpg` (jpg/jpeg/png/webp đã có trong IMG). Không upload ảnh trực tiếp. Số tồn được tính từ số lượng tổng mới trừ số đang được giữ/thuê. Không ẩn sách còn đơn đang xử lý.

Payload người dùng: `role` (CUSTOMER hoặc EMPLOYEE), `fullName`, `email`, `phone`, `detail` (địa chỉ hoặc chức vụ); `password` chỉ khi tạo mới, băm bcrypt ở backend và gọi TaoTaiKhoan. Sửa hồ sơ dùng transaction. Xóa tài khoản là khóa, không xóa lịch sử. Danh sách people trả cả tài khoản KH/NV hoạt động và đã khóa, kèm trường boolean IsActive; không trả PasswordHash. Có thể sửa hồ sơ/đặt lại mật khẩu khi bị khóa, nhưng tài khoản vẫn bị khóa cho đến khi mở khóa. Sách vẫn chỉ hiển thị sách đang hoạt động; chưa có UI khôi phục sách.

Doanh thu theo tháng này/tháng trước/năm nay: tiền RENT và FINE có PAID, theo PaidAt và UTC+7, không gồm tiền cọc/hoàn cọc. `revenue` có Period 0/1/2, Revenue và PaidCount. `summary` có Orders, PendingOrders. Chế độ DEMO chỉ thay đổi danh sách mẫu trong bộ nhớ, không dùng API.

## Mật khẩu và phiên đăng nhập V2

- Mật khẩu mới ít nhất 8 ký tự, tối đa 72 byte UTF-8, lưu bcrypt (cost 12). Không trả mật khẩu gốc hoặc PasswordHash. Không có API đặt lại mật khẩu hoặc khóa tài khoản ADMIN khác.
- JWT mới gắn với dấu xác thực HMAC của PasswordHash và ID tài khoản. Sau đổi/đặt lại mật khẩu, các JWT cũ bị từ chối. JWT phát hành trước bản V2 cũng bị từ chối: đăng xuất/đăng nhập lại ở tất cả app.
- Khóa tài khoản ngăn đăng nhập và gọi API được bảo vệ; giữ nguyên hồ sơ và lịch sử. Giữ quy tắc cũ: không khóa khách hàng còn đơn thuê chưa kết thúc. Khi mở khóa mà mật khẩu không đổi, JWT chưa hết hạn trước lúc khóa có thể hoạt động lại; nếu khóa vì sự cố bảo mật, đặt lại mật khẩu trước khi mở khóa.
- Chưa cưỡng chế đổi mật khẩu ở lần đăng nhập kế tiếp (cần phối hợp thêm ứng dụng Nhân viên/Khách hàng). Nhân viên/khách hàng có thể đổi mật khẩu qua endpoint me/password nếu app tương ứng hỗ trợ.
- Admin V2 và server.js V2 cần cập nhật cùng nhau. Khách hàng/nhân viên không cần đổi URL hay cấu trúc request đăng nhập, nhưng phải đăng nhập lại khi token không còn hợp lệ.
