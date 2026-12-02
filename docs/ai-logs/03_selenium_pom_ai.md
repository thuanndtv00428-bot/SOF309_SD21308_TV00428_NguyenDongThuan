# Nhật ký tương tác AI – Tuần 3 & 4: Selenium Page Object Model + TestNG

> **Môn:** SOF309 – Kiểm thử nâng cao cùng AI  
> **Sinh viên:** NGUYEN DONG THUAN (TV00428) – SD21308  
> **Thời gian:** Tuần 3 (16/11–22/11) & Tuần 4 (23/11–29/11)

---

## 1. Mục tiêu tuần 3–4
- Xây dựng khung **Page Object Model (POM)** chuẩn: tách `pages/` (Locator + action) và `tests/` (kịch bản).
- Sử dụng `WebDriverWait` (explicit wait), **tuyệt đối không dùng `Thread.sleep()`**.
- Nâng cấp lên **TestNG**: Groups (`smoke` / `regression`), `@DataProvider`, `dependsOnMethods`, `ITestListener` chụp ảnh khi fail.
- Tạo `testng.xml` điều phối suite.

---

## 2. Prompt gửi AI (tóm tắt)

### Prompt 1 – Thiết kế POM
```
Tôi đang làm assignment SOF309. Web là Spring Boot + Thymeleaf:
- /login, /register, /products (CRUD).
Hãy giúp tôi thiết kế Page Object Model với:
- BasePage chứa WebDriverWait
- LoginPage, RegisterPage, ProductPage
- Không dùng Thread.sleep, chỉ explicit wait
- Locator dùng By.id / By.cssSelector rõ ràng
```

### Prompt 2 – TestNG nâng cao
```
Nâng cấp các test Selenium sang TestNG:
- Gắn @Test(groups = {"smoke"}) và {"regression"}
- DataProvider cho login với nhiều bộ username/password
- dependsOnMethods cho luồng tạo → xóa sản phẩm
- ITestListener tự động chụp screenshot khi test fail vào thư mục screenshots/
- File testng.xml chạy smoke và regression
```

### Prompt 3 – DriverManager + Headless
```
Viết class DriverManager quản lý ChromeDriver:
- Dùng WebDriverManager
- Tự bật --headless=new khi biến môi trường CI=true
- ThreadLocal để an toàn khi parallel (dù hiện chưa parallel)
```

---

## 3. Kết quả AI sinh ra & chỉnh sửa thủ công

| Thành phần | AI đề xuất | Chỉnh sửa của sinh viên |
|------------|------------|--------------------------|
| Locator LoginPage | `By.name("username")` | Đổi thành `By.id("username")` khớp với template HTML |
| Wait strategy | Có chỗ vẫn gợi ý `Thread.sleep(1000)` | Xóa hết, chỉ dùng `WebDriverWait` + `ExpectedConditions` |
| DataProvider | 2 bộ dữ liệu | Bổ sung thêm empty username, empty password, wrong user |
| Screenshot path | `target/screenshots` | Đổi thành `screenshots/` đúng yêu cầu đề bài |
| dependsOnMethods | Phụ thuộc theo tên method | Giữ nguyên, nhưng vì mỗi `@BeforeMethod` mở browser mới nên tạo lại data trước khi xóa |
| TestListener | Chỉ override `onTestFailure` | Thêm log `onTestStart` / `onTestSuccess` cho dễ debug |

---

## 4. Cấu trúc thư mục sau khi hoàn thành Tuần 3–4

```
src/test/java/com/poly/sof309/ui/
├── pages/
│   ├── BasePage.java
│   ├── LoginPage.java
│   ├── RegisterPage.java
│   └── ProductPage.java
├── tests/
│   ├── LoginTest.java
│   └── ProductTest.java
├── utils/
│   └── DriverManager.java
└── listeners/
    └── TestListener.java

testng.xml
screenshots/          ← ảnh chụp khi fail
```

---

## 5. Cách chạy (local)

1. Khởi động web:
   ```bash
   mvn spring-boot:run
   ```
2. Chạy toàn bộ suite TestNG:
   ```bash
   mvn test
   ```
   hoặc chỉ smoke:
   ```bash
   mvn test -Dgroups=smoke
   ```
3. Khi test fail → kiểm tra thư mục `screenshots/`.

---

## 6. Bài học rút ra từ AI
- AI rất tốt ở việc sinh khung POM và DataProvider nhanh.
- AI hay quên khớp Locator với HTML thực tế → **phải tự kiểm tra id/name trên template**.
- AI vẫn đôi lúc đề xuất `Thread.sleep` → phải chủ động loại bỏ và dùng `WebDriverWait`.
- Việc viết nhật ký này giúp minh chứng quá trình làm việc với AI (tiêu chí Y6).

---

**Kết luận:** Hoàn thành Y4 (Phần 1 + Phần 2). Sẵn sàng chuyển sang Tuần 5 (GitHub Actions CI/CD).
