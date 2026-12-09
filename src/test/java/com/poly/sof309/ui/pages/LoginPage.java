package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL - Trang Đăng nhập
 * Chỉ quản lý Locator + hành động nghiệp vụ. Không chứa assert.
 * =========================================================================
 */
public class LoginPage extends BasePage {

    // Locators
    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.id("btnLogin");
    private final By lblErrorMessage = By.id("error-message");
    private final By linkRegister = By.linkText("Chưa có tài khoản? Đăng ký");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(txtUsername);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(txtUsername, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(txtPassword, password);
        return this;
    }

    public void clickLogin() {
        click(btnLogin);
    }

    /** Thực hiện đăng nhập đầy đủ */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return getText(lblErrorMessage);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(lblErrorMessage);
    }

    public void goToRegister() {
        click(linkRegister);
    }
}
