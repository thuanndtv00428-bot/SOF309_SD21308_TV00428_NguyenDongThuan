# Nhật ký AI: Debug lỗi Selenium & CI (Y5 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Trong quá trình chạy UI Test (Selenium + TestNG) và cấu hình GitHub Actions, gặp một số lỗi phổ biến:
  - `ElementNotInteractableException` / `TimeoutException` khi element chưa render.
  - Test fail trên CI vì Chrome không chạy headless.
  - App Spring Boot chưa sẵn sàng khi Selenium bắt đầu test trên GitHub Actions.
- Mục tiêu: Dùng AI phân tích stack trace, đề xuất cách sửa, rồi ghi nhận quá trình debug.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Tôi đang chạy Selenium test với Page Object Model + TestNG trên GitHub Actions (Ubuntu). 
> Gặp lỗi sau khi chạy pipeline:
> ```
> org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element located by By.cssSelector("#username")
> ...
> Caused by: org.openqa.selenium.NoSuchElementException: no such element: Unable to locate element: {"method":"css selector","selector":"#username"}
> ```
> Và đôi khi:
> ```
> org.openqa.selenium.WebDriverException: unknown error: Chrome failed to start: exited abnormally.
> (unknown error: DevToolsActivePort file doesn't exist)
> ```
> Hãy phân tích nguyên nhân và đưa ra giải pháp cụ thể cho:
> 1. Headless Chrome trên Ubuntu CI
> 2. Explicit wait đúng cách
> 3. Đảm bảo Spring Boot app đã sẵn sàng trước khi chạy test UI"

## 3. Kết quả do AI sinh ra (Raw Output)
AI đề xuất:
1. **Headless Chrome trên CI:**
```java
ChromeOptions options = new ChromeOptions();
if (System.getenv("CI") != null || Boolean.parseBoolean(System.getenv("HEADLESS"))) {
    options.addArguments("--headless=new");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    options.addArguments("--window-size=1920,1080");
    options.addArguments("--disable-gpu");
}
```
2. **Explicit Wait:**
```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
```
3. **CI Workflow:** Start app bằng `mvn spring-boot:run` ở background, đợi port 8080 sẵn sàng bằng vòng lặp curl trước khi `mvn test`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Điểm AI làm tốt:** Chỉ ra đúng bộ argument headless cần thiết cho Ubuntu runner và gợi ý explicit wait thay Thread.sleep.
- **Điểm cần chỉnh:**
  - AI đề xuất `--disable-gpu` (không còn cần thiết với `--headless=new`), mình bỏ đi.
  - AI gợi ý `System.getenv("CI") != null`, mình dùng `Boolean.parseBoolean(System.getenv("CI"))` vì GitHub Actions set `CI=true`.
  - Bổ sung thêm bước Install Google Chrome trong workflow vì image Ubuntu mặc định không có Chrome.
- **Kết quả sau sửa:** Pipeline chạy xanh, artifact `test-execution-results` chứa surefire-reports + screenshots (nếu có fail).

## 5. Minh chứng
- File `DriverManager.java` đã hỗ trợ headless khi `CI=true` hoặc `HEADLESS=true`.
- File `.github/workflows/test.yml` đã start app background + upload artifact.
