# Nhật ký AI: Thiết kế Test Plan & Test Case (Y2)

## 1. Ngữ cảnh & Mục tiêu
- Cần thiết kế Test Plan và bộ Test Case chi tiết cho module Auth (Đăng ký/Đăng nhập) và Product (CRUD) dựa trên đặc tả nghiệp vụ trong `docs/SPECIFICATIONS.md`.
- Áp dụng kỹ thuật Phân vùng tương đương (Equivalence Partitioning) và Phân tích giá trị biên (Boundary Value Analysis).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ dự án Web của tôi:
> [Dán toàn bộ nội dung SPECIFICATIONS.md]
> 
> Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế:
> 1. Test Plan (mục tiêu, phạm vi, chiến lược, tiêu chí hoàn thành)
> 2. Bộ Test Case chi tiết dạng bảng cho Controller/Service Auth và Product.
> 
> Yêu cầu: Có test case Positive, Negative, Boundary, Exception Testing.
> Format bảng markdown với các cột: Test Case ID, Chức năng, Mô tả, Loại test, Các bước, Test Data, Kết quả mong đợi, Trạng thái."

## 3. Kết quả do AI sinh ra (Raw Output)
AI đã sinh ra:
- Cấu trúc Test Plan đầy đủ (mục tiêu, In/Out-of-scope, chiến lược, môi trường, exit criteria).
- Bảng Test Case cho Login (5 cases), Register (12 cases bao gồm boundary username 4/5/20/21, password, email, confirm, DuplicateUserException), Product (14 cases bao gồm boundary price/quantity, DuplicateProductException, IllegalArgumentException).

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Điểm AI làm tốt:** Phân biệt rõ Boundary Value (username length, price=0, quantity=0/-1), Exception cases rõ ràng.
- **Điểm cần chỉnh:**
  - AI đề xuất một số Test Data không khớp 100% với message lỗi thực tế trong code (ví dụ message "Username phải từ 5 đến 20 ký tự"). → Đã đối chiếu lại source `AuthService.validateRegister()` và `ProductService.validate()` để chỉnh message mong đợi cho chính xác.
  - Bổ sung thêm test case case-insensitive cho duplicate product name.
  - Thêm cột kỹ thuật tóm tắt (Equivalence / Boundary / Exception) ở cuối file.
- **Kết quả cuối:** File `docs/TEST_PLAN.md` và `docs/TEST_CASES.md` đã được hoàn thiện và đồng bộ với code thực tế.
