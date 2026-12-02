# BỘ KỊCH BẢN KIỂM THỬ (TEST CASES)

* **Dự án:** Hệ thống Quản lý Sản phẩm (SOF309 Demo)
* **Kỹ thuật:** Equivalence Partitioning + Boundary Value Analysis
* **Sinh viên:** NGUYEN DONG THUAN - SD21308_TV00428

---

## A. MODULE AUTH – ĐĂNG NHẬP

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái |
|:---:|:---:|:---|:---:|:---|:---|:---|:---:|
| **TC_AUTH_01** | Login | Đăng nhập thành công với tài khoản đúng | Positive | 1. Gọi `authService.login(username, password)` | `admin` / `123456` | `true` | Pass |
| **TC_AUTH_02** | Login | Đăng nhập thất bại khi để trống mật khẩu | Negative | 1. Gọi login với password rỗng | `admin` / `""` | `false` | Pass |
| **TC_AUTH_03** | Login | Đăng nhập thất bại khi để trống username | Negative | 1. Gọi login với username blank | `""` / `123456` | `false` | Pass |
| **TC_AUTH_04** | Login | Đăng nhập thất bại với mật khẩu sai | Negative | 1. Gọi login với password sai | `admin` / `wrongpass` | `false` | Pass |
| **TC_AUTH_05** | Login | Đăng nhập thất bại với username không tồn tại | Negative | 1. Gọi login với user không có | `unknown` / `123456` | `false` | Pass |

---

## B. MODULE AUTH – ĐĂNG KÝ (Validation + Boundary)

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái |
|:---:|:---:|:---|:---:|:---|:---|:---|:---:|
| **TC_REG_01** | Register | Đăng ký thành công với dữ liệu hợp lệ | Positive | 1. Gọi `authService.register(...)` | username=`user01`, email=`user01@poly.edu.vn`, pass=`Pass@123`, confirm=`Pass@123` | User được tạo, không exception | Pass |
| **TC_REG_02** | Register | Username biên dưới (5 ký tự) – hợp lệ | Positive (Boundary) | 1. validateRegister | username=`abcde` (5 ký tự) | Không lỗi username | Pass |
| **TC_REG_03** | Register | Username biên trên (20 ký tự) – hợp lệ | Positive (Boundary) | 1. validateRegister | username=`abcdefghij1234567890` (20 ký tự) | Không lỗi username | Pass |
| **TC_REG_04** | Register | Username < 5 ký tự – không hợp lệ | Negative (Boundary) | 1. validateRegister | username=`abcd` (4 ký tự) | Lỗi "Username phải từ 5 đến 20 ký tự" | Pass |
| **TC_REG_05** | Register | Username > 20 ký tự – không hợp lệ | Negative (Boundary) | 1. validateRegister | username=`abcdefghijklmnopqrstu` (21 ký tự) | Lỗi "Username phải từ 5 đến 20 ký tự" | Pass |
| **TC_REG_06** | Register | Username trống | Negative | 1. validateRegister | username=`""` | Lỗi "Username không được để trống" | Pass |
| **TC_REG_07** | Register | Email sai định dạng | Negative | 1. validateRegister | email=`abc@` | Lỗi "Email không đúng định dạng" | Pass |
| **TC_REG_08** | Register | Password < 8 ký tự | Negative (Boundary) | 1. validateRegister | password=`Pass@12` (7 ký tự) | Lỗi "Mật khẩu phải từ 8 ký tự" | Pass |
| **TC_REG_09** | Register | Password không có ký tự đặc biệt | Negative | 1. validateRegister | password=`Password1` | Lỗi "Mật khẩu phải có ít nhất 1 ký tự đặc biệt" | Pass |
| **TC_REG_10** | Register | Confirm password không khớp | Negative | 1. validateRegister | pass=`Pass@123`, confirm=`Pass@124` | Lỗi "Xác nhận mật khẩu không khớp" | Pass |
| **TC_REG_11** | Register | Username đã tồn tại → ném DuplicateUserException | Negative (Exception) | 1. Gọi register với username=`admin` | admin / admin@poly.edu.vn / Pass@123 / Pass@123 | Ném `DuplicateUserException` | Pass |
| **TC_REG_12** | Register | Dữ liệu validation fail → ném ValidationException | Negative (Exception) | 1. Gọi register với username ngắn | username=`ab` | Ném `ValidationException` | Pass |

---

## C. MODULE PRODUCT – CRUD

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái |
|:---:|:---:|:---|:---:|:---|:---|:---|:---:|
| **TC_PROD_01** | Add | Thêm sản phẩm thành công | Positive | 1. Gọi `productService.add(name, price, qty)` | name=`Bàn phím cơ`, price=`1500000`, qty=`20` | Product được tạo, có id > 0 | Pass |
| **TC_PROD_02** | Add | Giá biên dưới hợp lệ (price = 0.01) | Positive (Boundary) | 1. add | price=`0.01` | Thành công | Pass |
| **TC_PROD_03** | Add | Giá = 0 → không hợp lệ | Negative (Boundary) | 1. add | price=`0` | Ném `ValidationException` ("Giá bán phải lớn hơn 0") | Pass |
| **TC_PROD_04** | Add | Giá âm → không hợp lệ | Negative | 1. add | price=`-100` | Ném `ValidationException` | Pass |
| **TC_PROD_05** | Add | Số lượng = 0 → hợp lệ | Positive (Boundary) | 1. add | quantity=`0` | Thành công | Pass |
| **TC_PROD_06** | Add | Số lượng âm → không hợp lệ | Negative (Boundary) | 1. add | quantity=`-1` | Ném `ValidationException` | Pass |
| **TC_PROD_07** | Add | Tên sản phẩm trống | Negative | 1. add | name=`""` | Ném `ValidationException` | Pass |
| **TC_PROD_08** | Add | Tên sản phẩm trùng → DuplicateProductException | Negative (Exception) | 1. add với tên đã có sẵn | name=`Laptop Dell XPS` | Ném `DuplicateProductException` | Pass |
| **TC_PROD_09** | Update | Cập nhật sản phẩm thành công | Positive | 1. update id tồn tại | id=1, name mới hợp lệ | Product được cập nhật | Pass |
| **TC_PROD_10** | Update | Cập nhật id không tồn tại | Negative (Exception) | 1. update id=9999 | id=`9999` | Ném `IllegalArgumentException` | Pass |
| **TC_PROD_11** | Delete | Xóa sản phẩm thành công | Positive | 1. delete id tồn tại | id hợp lệ | Xóa thành công | Pass |
| **TC_PROD_12** | Delete | Xóa id không tồn tại | Negative (Exception) | 1. delete id=9999 | id=`9999` | Ném `IllegalArgumentException` | Pass |
| **TC_PROD_13** | Find | Tìm theo id tồn tại | Positive | 1. findById | id hợp lệ | Trả về Product | Pass |
| **TC_PROD_14** | Find | Tìm theo id không tồn tại | Negative | 1. findById | id=`9999` | Trả về `null` | Pass |

---

## D. TÓM TẮT KỸ THUẬT ÁP DỤNG
* **Equivalence Partitioning:** Username (hợp lệ 5-20 / <5 / >20 / trống), Price (>0 / ≤0), Quantity (≥0 / <0).
* **Boundary Value Analysis:** Username length 4,5,20,21; Price 0, 0.01; Quantity -1, 0.
* **Exception Testing:** `assertThrows(DuplicateUserException.class)`, `assertThrows(ValidationException.class)`, `assertThrows(DuplicateProductException.class)`, `assertThrows(IllegalArgumentException.class)`.
* **Parameterized Test:** `@ParameterizedTest` + `@CsvSource` cho các giá trị biên username, password, price, quantity.
