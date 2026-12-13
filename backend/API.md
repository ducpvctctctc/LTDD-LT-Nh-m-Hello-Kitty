# API THƯ VIỆN LÁ SÁCH

Base URL local: `http://127.0.0.1:5088`. JSON; private routes require header `Authorization: Bearer <JWT>`.

| Phương thức | Endpoint | Vai trò | Ý nghĩa |
|---|---|---|---|
| GET | `/` | Public | Kiểm tra server |
| GET | `/api/test-db` | Public/dev | Kiểm tra tên DB và số sách |
| GET | `/api/categories` | Public | Danh mục sách |
| GET | `/api/books` | Public | Tất cả sách, `q`, `categoryId` |
| GET | `/api/books/:id` | Public | Sách, ảnh phụ, đánh giá |
| GET | `/api/recommendations` | Public | Sách được thuê nhiều |
| POST | `/api/auth/register` | Public | Tạo CUSTOMER với `DangKyKhachHang` |
| POST | `/api/auth/login` | Public | Trả JWT |
| GET/PUT | `/api/me` | Đăng nhập | Thông tin và chỉnh sửa |
| PUT | `/api/me/password` | Đăng nhập | Đổi mật khẩu |
| GET | `/api/favorites` | CUSTOMER | Sách đã lưu |
| POST/DELETE | `/api/favorites/:id` | CUSTOMER | Lưu / bỏ lưu |
| POST | `/api/books/:id/view` | CUSTOMER | Ghi lịch sử xem |
| GET | `/api/cart` | CUSTOMER | Xem giỏ |
| PUT/DELETE | `/api/cart/:id` | CUSTOMER | Thay số lượng / xóa |
| POST | `/api/orders` | CUSTOMER | Đặt thuê từ giỏ |
| GET | `/api/orders` | CUSTOMER | Lịch sử đặt thuê |
| GET | `/api/orders/:id` | Đăng nhập | Chi tiết, kiểm quyền chủ đơn |
| POST | `/api/orders/:id/cancel` | CUSTOMER | Hủy khi PENDING |
| GET | `/api/notifications` | Đăng nhập | Danh sách thông báo |
| POST | `/api/notifications/:id/read` | Đăng nhập | Đánh dấu đã đọc |
| POST | `/api/reviews/:id` | CUSTOMER đã thuê | Đánh giá sách |
| GET/POST | `/api/support` | CUSTOMER | Gửi/xem yêu cầu hỗ trợ |
| GET | `/api/staff/orders` | EMPLOYEE/ADMIN | Xem đơn |
| POST | `/api/staff/orders/:id/approve` | EMPLOYEE/ADMIN | Duyệt, trừ số lượng tồn |
| POST | `/api/staff/orders/:id/reject` | EMPLOYEE/ADMIN | Từ chối đơn chờ |
| POST | `/api/staff/orders/:id/activate` | EMPLOYEE/ADMIN | Bàn giao sách, bắt đầu hạn thuê |
| POST | `/api/staff/orders/:id/return` | EMPLOYEE | Trả đủ sách trạng thái tốt |
| GET | `/api/staff/payments` | EMPLOYEE/ADMIN | Xem thanh toán chờ |
| POST | `/api/staff/payments/:id/confirm` | EMPLOYEE/ADMIN | Xác nhận nhận tiền **thủ công** |
| GET | `/api/staff/tickets` | EMPLOYEE/ADMIN | Danh sách hỗ trợ |
| POST | `/api/staff/tickets/:id/resolve` | EMPLOYEE/ADMIN | Kết thúc phiếu hỗ trợ |
| POST | `/api/admin/users` | ADMIN | Tạo EMPLOYEE/ADMIN |
| POST | `/api/admin/books` | ADMIN | Thêm sách |
| PATCH | `/api/admin/books/:id` | ADMIN | Sửa tên, tác giả, giá, cọc |
| GET | `/api/admin/summary` | ADMIN | Tổng quan số liệu |

## Ví dụ tạo đơn

`PUT /api/cart/1` với `{"quantity": 2}`. Sau đó `POST /api/orders`:

```json
{
  "rentalDays": 3,
  "paymentMethod": "AT_COUNTER",
  "discountCode": "LASACH10",
  "note": "Nhận tại thư viện"
}
```

Đơn ban đầu ở `PENDING`. Duyệt đơn mới trừ tồn; khi trả đầy đủ mới cộng tồn. Dữ liệu thanh toán không phải giao dịch ngân hàng thật.

## Ảnh sách

Cột `Books.CoverUrl` lưu `/img/book-01.jpg`. Backend tự phục vụ ảnh trong thư mục `IMG`, không lưu ảnh dạng BLOB trong SQL Server.

## An toàn

Admin và nhân viên **không thể tự đăng ký** qua `/api/auth/register`. Tạo admin đầu tiên bằng script nội bộ với SQL account đã có quyền EXECUTE. Tránh mở Backend trực tiếp ra Internet; cần HTTPS, bảo vệ JWT, rate limiting và giám sát đầy đủ nếu phát hành thật.
