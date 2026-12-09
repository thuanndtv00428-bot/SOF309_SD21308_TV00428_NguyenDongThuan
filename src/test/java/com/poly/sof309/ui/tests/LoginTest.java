package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] Kịch bản Selenium + TestNG
 * - Groups: smoke / regression
 * - DataProvider: Data-Driven login
 * - dependsOnMethods
 * =========================================================================
 */
public class LoginTest {

    private WebDriver driver;
    private LoginPage loginPage;
    private final String BASE_URL = "http://localhost:8080";

    @BeforeClass
    public void setUpClass() {
        // App phải chạy sẵn ở localhost:8080 trước khi chạy test UI
        System.out.println("=== LoginTest suite starting. Ensure Spring Boot is running on :8080 ===");
    }

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quitDriver();
    }

    // ===================== SMOKE TESTS =====================

    @Test(groups = {"smoke"}, priority = 1)
    public void testLoginSuccess() {
        loginPage.open(BASE_URL);
        loginPage.login("admin", "123456");
        Assert.assertTrue(
                loginPage.getCurrentUrl().contains("/home"),
                "Sau đăng nhập thành công phải redirect về /home"
        );
    }

    @Test(groups = {"smoke"}, priority = 2,
          dataProvider = "loginAccounts")
    public void testLoginDataDriven(String username, String password, boolean expectedSuccess) {
        loginPage.open(BASE_URL);
        loginPage.login(username, password);

        if (expectedSuccess) {
            Assert.assertTrue(
                    loginPage.getCurrentUrl().contains("/home"),
                    "Login thành công phải về /home | user=" + username
            );
        } else {
            Assert.assertTrue(
                    loginPage.getCurrentUrl().contains("/login") || loginPage.isErrorDisplayed(),
                    "Login thất bại phải ở lại /login và hiện lỗi | user=" + username
            );
        }
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][]{
                // username, password, expectedSuccess
                {"admin", "123456", true},
                {"admin", "wrongPass", false},
                {"", "123456", false},
                {"admin", "", false},
                {"unknownUser", "123456", false}
        };
    }

    // ===================== REGRESSION TESTS =====================

    @Test(groups = {"regression"}, priority = 10)
    public void testLoginEmptyUsername() {
        loginPage.open(BASE_URL);
        loginPage.login("", "123456");
        Assert.assertTrue(loginPage.isErrorDisplayed() || loginPage.getCurrentUrl().contains("/login"));
        if (loginPage.isErrorDisplayed()) {
            Assert.assertTrue(
                    loginPage.getErrorMessage().toLowerCase().contains("username") ||
                    loginPage.getErrorMessage().toLowerCase().contains("trống"),
                    "Phải báo lỗi username trống"
            );
        }
    }

    @Test(groups = {"regression"}, priority = 11)
    public void testLoginEmptyPassword() {
        loginPage.open(BASE_URL);
        loginPage.login("admin", "");
        Assert.assertTrue(loginPage.isErrorDisplayed() || loginPage.getCurrentUrl().contains("/login"));
        if (loginPage.isErrorDisplayed()) {
            Assert.assertTrue(
                    loginPage.getErrorMessage().toLowerCase().contains("mật khẩu") ||
                    loginPage.getErrorMessage().toLowerCase().contains("trống"),
                    "Phải báo lỗi mật khẩu trống"
            );
        }
    }

    @Test(groups = {"regression"}, priority = 12)
    public void testLoginWrongCredentials() {
        loginPage.open(BASE_URL);
        loginPage.login("admin", "saiMatKhau999");
        Assert.assertTrue(loginPage.isErrorDisplayed(), "Phải hiện thông báo lỗi");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Sai tên đăng nhập") ||
                loginPage.getErrorMessage().toLowerCase().contains("sai"),
                "Nội dung lỗi phải thông báo sai tài khoản/mật khẩu"
        );
    }
}
