# ĐẶC TẢ NGHIỆP VỤ WEB CÁ NHÂN (SPECIFICATIONS)
> *Dùng làm ngữ cảnh (Context) gửi cho AI để sinh Test Plan & Test Case chính xác theo dự án riêng của bạn.*

---

## 1. THÔNG TIN DỰ ÁN
* **Tên đề tài:** Hệ thống Quản lý Sản phẩm (SOF309 Demo) – Đăng ký / Đăng nhập + CRUD Sản phẩm
* **Công nghệ:** Java 17, Spring Boot (Controller + Service in-memory), JUnit 5
* **URL chạy local:** `http://localhost:8080`
* **Package chính:** `com.poly.sof309`

## 2. QUY TẮC NGHIỆP VỤ (BUSINESS RULES)

### 2.1. Chức năng Đăng ký (`POST /register`)
Form gồm các trường:
| Trường | Ràng buộc validation |
|--------|----------------------|
| `username` | Bắt buộc, không được để trống/blank; độ dài từ **5 đến 20 ký tự** |
| `email` | Bắt buộc; phải đúng định dạng email (regex: `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`) |
| `password` | Bắt buộc; tối thiểu **8 ký tự**; phải chứa **ít nhất 1 ký tự đặc biệt** (không phải chữ/số) |
| `confirmPassword` | Phải khớp với `password` |

- Nếu validation fail → ném `ValidationException` (chứa danh sách lỗi).
- Nếu username đã tồn tại (không phân biệt hoa thường) → ném `DuplicateUserException("Username đã tồn tại")`.
- Tài khoản mặc định có sẵn: `admin` / `123456` (email: admin@poly.edu.vn).

### 2.2. Chức năng Đăng nhập (`POST /login`)
- Kiểm tra `username` và `password` không được trống.
- Nếu password trống → trả về view login kèm lỗi `"Mật khẩu không được để trống"`.
- Nếu username trống → trả về view login kèm lỗi `"Username không được để trống"`.
- Nếu sai tài khoản/mật khẩu → lỗi `"Sai tên đăng nhập hoặc mật khẩu"`.
- Đăng nhập thành công → lưu `user` vào session và redirect `/home`.

### 2.3. Chức năng CRUD Sản phẩm (`/products`)
| Trường | Ràng buộc validation |
|--------|----------------------|
| `name` | Bắt buộc, không được để trống/blank |
| `price` | Phải **lớn hơn 0** (`price > 0`) |
| `quantity` | Phải **lớn hơn hoặc bằng 0** (`quantity >= 0`) |

- Thêm mới / Cập nhật: nếu tên sản phẩm đã tồn tại (không phân biệt hoa thường, trừ chính bản ghi đang sửa) → ném `DuplicateProductException("Tên sản phẩm đã tồn tại")`.
- Validation fail → ném `ValidationException`.
- Xóa / Sửa với id không tồn tại → ném `IllegalArgumentException`.
- Dữ liệu khởi tạo sẵn: "Laptop Dell XPS" (25.000.000, 10), "Chuột Logitech" (350.000, 50).

### 2.4. Các URL chính
| URL | Phương thức | Mô tả |
|-----|-------------|-------|
| `/` | GET | Redirect → `/login` |
| `/login` | GET/POST | Form đăng nhập |
| `/register` | GET/POST | Form đăng ký |
| `/home` | GET | Trang chủ (yêu cầu đăng nhập) |
| `/logout` | GET | Đăng xuất |
| `/products` | GET | Danh sách sản phẩm (yêu cầu đăng nhập) |
| `/products/new` | GET | Form thêm sản phẩm |
| `/products/{id}/edit` | GET | Form sửa sản phẩm |
| `/products/save` | POST | Lưu (thêm/sửa) sản phẩm |
| `/products/{id}/delete` | POST | Xóa sản phẩm |

## 3. NGOẠI LỆ NGHIỆP VỤ
* `ValidationException` – dữ liệu form vi phạm rule (chứa `List<String> errors`).
* `DuplicateUserException` – username đã tồn tại khi đăng ký.
* `DuplicateProductException` – tên sản phẩm đã tồn tại khi thêm/sửa.
* `IllegalArgumentException` – không tìm thấy sản phẩm theo id.

## 4. GHI CHÚ KỸ THUẬT
* Dữ liệu lưu **in-memory** (ConcurrentHashMap / ConcurrentSkipListMap), không cần database.
* Service layer chứa toàn bộ business logic → phù hợp Unit Test thuần (không cần Spring Context).
