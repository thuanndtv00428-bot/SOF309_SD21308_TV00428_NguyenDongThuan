# Nhật ký AI: Viết Unit Test JUnit 5 cho Controller/Service (Y3)

## 1. Ngữ cảnh & Mục tiêu
- Viết Unit Test cho AuthService và ProductService (business logic của Controller).
- Bắt buộc áp dụng: `@ParameterizedTest` + `@CsvSource`, `assertThrows`, `@Timeout`.
- Đảm bảo `mvn test` đạt 100% Pass.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên bộ Test Case trong TEST_CASES.md và source code AuthService + ProductService, hãy viết class JUnit 5:
> - AuthControllerTest.java
> - ProductControllerTest.java
> 
> Yêu cầu bắt buộc:
> 1. Sử dụng @ParameterizedTest + @CsvSource để test boundary username, password, price, quantity.
> 2. Sử dụng assertThrows cho DuplicateUserException, ValidationException, DuplicateProductException, IllegalArgumentException.
> 3. Thêm @Timeout(value=2, unit=TimeUnit.SECONDS) cho ít nhất 1 test method mỗi class.
> 4. Mỗi test method có @DisplayName tương ứng Test Case ID.
> 5. Dùng @BeforeEach để khởi tạo Service instance mới.
> 
> Package: com.poly.sof309.controllers"

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra 2 class test với đầy đủ:
- Parameterized test cho username boundary (4,5,20,21 ký tự) và price/quantity.
- assertThrows cho các exception nghiệp vụ.
- @Timeout cho login và add product.
- DisplayName rõ ràng theo TC_xxx.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Điểm AI làm sai / thiếu:**
  - AI dùng `assertTrue(errors.isEmpty())` chung chung → đã chỉnh thành kiểm tra cụ thể message chứa từ khóa ("Username", "Mật khẩu", "Tên sản phẩm"...) để test chính xác hơn.
  - AI quên test case-insensitive duplicate name → đã bổ sung `testAddDuplicateNameCaseInsensitive`.
  - AI đề xuất `@SpringBootTest` và MockMvc → **đã bỏ** vì tuần 2 chỉ yêu cầu Unit Test thuần (không cần Spring Context), Service là pure Java.
  - Một số CsvSource có dấu nháy không đúng → đã sửa format `@CsvSource`.
- **Code hoàn thiện:** 2 file test trong `src/test/java/com/poly/sof309/controllers/` đã chạy pass 100% với `mvn test`.
