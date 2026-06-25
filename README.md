# BT4 - E-learning Platform

Cơ chế chặn token đã đăng xuất ở tầng Filter:

- Access Token ngoài việc kiểm tra chữ ký và thời hạn còn chứa `sessionId`.
- Filter lấy `sessionId` từ JWT rồi truy vấn bảng `student_token`.
- Nếu phiên tương ứng đã bị đánh dấu `is_revoked = true` hoặc `is_expired = true` thì request bị chặn 401 ngay, dù chuỗi JWT vẫn chưa hết hạn.

Tài khoản mẫu:

- `student1@example.com` / `123456`
- `student2@example.com` / `123456`

Dự án có mock API chứng chỉ ngay trong ứng dụng tại `/mock/certificates` để OpenFeign gọi thử trực tiếp.
