# Nhật ký AI: Cấu hình GitHub Actions CI/CD (Y5)

## 1. Ngữ cảnh & Mục tiêu
- Cần thiết lập pipeline CI/CD tự động chạy Unit Test (JUnit) + UI Test (Selenium/TestNG) mỗi khi push hoặc mở Pull Request.
- Yêu cầu: Chạy headless Chrome trên `ubuntu-latest`, upload báo cáo surefire + screenshots lên Artifacts với tên `test-execution-results`.
- App Spring Boot phải được start trước khi Selenium test chạy.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Viết file `.github/workflows/test.yml` cho dự án Maven + Spring Boot + Selenium + TestNG với các yêu cầu sau:
> - Trigger: push và pull_request vào main/master, thêm workflow_dispatch
> - Dùng JDK 17 (temurin) + cache Maven
> - Cài Google Chrome trên Ubuntu
> - Start Spring Boot app ở background (mvn spring-boot:run), đợi port 8080 sẵn sàng bằng curl
> - Chạy `mvn test` với biến môi trường CI=true và HEADLESS=true
> - Upload artifact tên `test-execution-results` gồm: target/surefire-reports/, screenshots/, app.log (if: always())
> - Dừng app sau khi test xong
> Hãy giải thích từng step ngắn gọn."

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra workflow hoàn chỉnh với các step:
1. Checkout
2. Setup JDK 17 + Maven cache
3. Install Google Chrome
4. Start Spring Boot (nohup + loop curl)
5. Run tests với env CI/HEADLESS
6. Upload artifact (always)
7. Kill process

AI cũng giải thích:
- `if: always()` để vẫn upload report kể cả khi test fail.
- Dùng `nohup ... &` + pid file để quản lý process background.
- Vòng lặp curl để tránh race condition (test chạy trước khi app sẵn sàng).

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Giữ nguyên hầu hết cấu trúc** vì AI đã đúng yêu cầu đề bài.
- **Chỉnh nhỏ:**
  - Tăng số lần retry đợi app (40 lần × 3s) vì lần đầu Maven download dependency có thể lâu.
  - Thêm `pkill -f "sof309"` ở bước stop để chắc chắn kill hết process.
  - Thêm `if-no-files-found: ignore` để tránh fail workflow khi thư mục screenshots trống (test pass hết).
- **Kết quả:** Tab Actions trên GitHub sáng xanh (Success), có thể tải artifact `test-execution-results.zip`.

## 5. File liên quan
- `.github/workflows/test.yml`
- `src/test/java/com/poly/sof309/ui/utils/DriverManager.java` (hỗ trợ headless)
