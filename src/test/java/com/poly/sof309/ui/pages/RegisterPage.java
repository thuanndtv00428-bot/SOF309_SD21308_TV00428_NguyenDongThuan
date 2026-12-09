package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL - Trang Đăng ký
 * =========================================================================
 */
public class RegisterPage extends BasePage {

    private final By txtUsername = By.id("username");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By btnRegister = By.id("btnRegister");
    private final By errorList = By.id("error-list");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitVisible(txtUsername);
        return this;
    }

    public RegisterPage enterUsername(String username) {
        type(txtUsername, username);
        return this;
    }

    public RegisterPage enterEmail(String email) {
        type(txtEmail, email);
        return this;
    }

    public RegisterPage enterPassword(String password) {
        type(txtPassword, password);
        return this;
    }

    public RegisterPage enterConfirmPassword(String confirm) {
        type(txtConfirmPassword, confirm);
        return this;
    }

    public void clickRegister() {
        click(btnRegister);
    }

    public void register(String username, String email, String password, String confirmPassword) {
        enterUsername(username);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        clickRegister();
    }

    public boolean hasErrors() {
        return isDisplayed(errorList);
    }

    public String getErrorText() {
        return getText(errorList);
    }
}
