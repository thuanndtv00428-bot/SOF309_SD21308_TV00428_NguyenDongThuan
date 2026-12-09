# KẾ HOẠCH KIỂM THỬ (TEST PLAN)

* **Dự án:** Hệ thống Quản lý Sản phẩm (SOF309 Demo) – Auth + CRUD Product
* **Sinh viên:** NGUYEN DONG THUAN - SD21308_TV00428
* **Môn học:** SOF309 – Kiểm thử nâng cao cùng AI
* **Phiên bản:** 1.0 (Tuần 1-2)

---

## 1. MỤC TIÊU KIỂM THỬ
* Kiểm thử logic backend (Unit Test với **JUnit 5** cho Service/Controller layer).
* Áp dụng kỹ thuật **Phân vùng tương đương (Equivalence Partitioning)** và **Phân tích giá trị biên (Boundary Value Analysis)**.
* Kiểm thử ngoại lệ nghiệp vụ (`assertThrows`) và timeout.
* Chuẩn bị nền tảng cho Automation UI Test (Selenium POM) ở các tuần sau.
* Tích hợp kiểm thử tự động với GitHub Actions CI/CD (tuần 5).

## 2. PHẠM VI KIỂM THỬ

### 2.1. In-Scope
| Module | Chức năng | Loại test |
|--------|-----------|-----------|
| Auth | Đăng ký (validation + duplicate) | Unit Test (Parameterized + Exception) |
| Auth | Đăng nhập (success / fail / empty) | Unit Test |
| Product | Thêm sản phẩm (validation biên + duplicate) | Unit Test (Parameterized + Exception) |
| Product | Cập nhật / Xóa sản phẩm | Unit Test + Exception |
| Product | Tìm kiếm theo id / danh sách | Unit Test |

### 2.2. Out-of-Scope
* Kiểm thử hiệu năng (Performance / Load Test).
* Kiểm thử bảo mật chuyên sâu (SQL Injection, XSS, CSRF…).
* Kiểm thử giao diện UI (sẽ thực hiện ở Tuần 3-4 với Selenium).
* Kiểm thử tích hợp với database thật (dữ liệu in-memory).

## 3. CHIẾN LƯỢC KIỂM THỬ
1. **Unit Test Service Layer** (ưu tiên): Vì toàn bộ business rule nằm ở `AuthService` và `ProductService`.
2. **Parameterized Test** (`@ParameterizedTest` + `@CsvSource` / `@ValueSource`): Kiểm tra nhiều giá trị biên trong 1 method.
3. **Exception Testing** (`assertThrows`): Xác nhận hệ thống ném đúng loại exception khi vi phạm nghiệp vụ.
4. **Timeout Testing** (`@Timeout`): Đảm bảo hàm không bị treo vô hạn.
5. **Positive / Negative cases**: Kết hợp test case hợp lệ và không hợp lệ theo bảng Test Case.

## 4. MÔI TRƯỜNG KIỂM THỬ
* JDK 17
* Maven 3.x
* JUnit Jupiter 5.10.2
* IDE: IntelliJ IDEA / VS Code
* Lệnh chạy: `mvn test` hoặc `mvn test -Dtest=*ControllerTest,*ServiceTest`

## 5. TIÊU CHÍ HOÀN THÀNH (EXIT CRITERIA)
* [x] 100% test script thực thi **Pass** (BUILD SUCCESS, 0 Failure, 0 Error).
* [x] Có áp dụng `@ParameterizedTest` và `assertThrows()`.
* [x] Có file minh chứng AI: `docs/ai-logs/01_test_design_ai.md` và `02_junit_script_ai.md`.
* [ ] Pipeline GitHub Actions báo xanh (Tuần 5).

## 6. RỦI RO & GIẢM THIỂU
| Rủi ro | Mức độ | Cách giảm thiểu |
|--------|--------|-----------------|
| Service phụ thuộc trạng thái in-memory | Trung bình | Mỗi test method tạo instance Service mới hoặc reset dữ liệu |
| Spring annotation gây lỗi compile khi không có dependency | Cao | Chỉ test Service thuần (không load Spring Context ở tuần 2) |
| Test flaky do concurrency | Thấp | Dùng ConcurrentHashMap sẵn có trong Service |

## 7. LỊCH TRÌNH
| Tuần | Nội dung | Trạng thái |
|------|----------|------------|
| Tuần 1 | Đặc tả + Test Plan + Test Case | Hoàn thành |
| Tuần 2 | Viết Unit Test JUnit 5 nâng cao | Hoàn thành |
| Tuần 3-4 | Selenium POM + TestNG | Chưa làm |
| Tuần 5 | GitHub Actions CI/CD | Chưa làm |
