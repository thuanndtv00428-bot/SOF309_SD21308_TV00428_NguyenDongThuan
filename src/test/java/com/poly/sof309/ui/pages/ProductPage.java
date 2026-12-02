package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL - Trang Sản phẩm (CRUD)
 * =========================================================================
 */
public class ProductPage extends BasePage {

    // List page
    private final By btnAddProduct = By.id("btnAddProduct");
    private final By productTable = By.id("productTable");
    private final By successMessage = By.id("success-message");
    private final By errorMessage = By.id("error-message");
    private final By productNames = By.cssSelector(".product-name");

    // Form page
    private final By txtName = By.id("name");
    private final By txtPrice = By.id("price");
    private final By txtQuantity = By.id("quantity");
    private final By btnSave = By.id("btnSave");
    private final By errorList = By.id("error-list");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage openList(String baseUrl) {
        driver.get(baseUrl + "/products");
        waitVisible(productTable);
        return this;
    }

    public void clickAddProduct() {
        click(btnAddProduct);
        waitVisible(txtName);
    }

    public ProductPage enterName(String name) {
        type(txtName, name);
        return this;
    }

    public ProductPage enterPrice(String price) {
        type(txtPrice, price);
        return this;
    }

    public ProductPage enterQuantity(String quantity) {
        type(txtQuantity, quantity);
        return this;
    }

    public void clickSave() {
        click(btnSave);
    }

    /** Thêm sản phẩm mới từ trang danh sách */
    public void addProduct(String name, String price, String quantity) {
        clickAddProduct();
        enterName(name);
        enterPrice(price);
        enterQuantity(quantity);
        clickSave();
    }

    public String getSuccessMessage() {
        return getText(successMessage);
    }

    public boolean isSuccessDisplayed() {
        return isDisplayed(successMessage);
    }

    public boolean hasFormErrors() {
        return isDisplayed(errorList);
    }

    public List<WebElement> getProductNameElements() {
        waitVisible(productTable);
        return driver.findElements(productNames);
    }

    public boolean isProductPresent(String name) {
        return getProductNameElements().stream()
                .anyMatch(el -> el.getText().equalsIgnoreCase(name));
    }

    public void deleteProductByName(String name) {
        waitVisible(productTable);
        // Tìm hàng chứa tên rồi click nút Xóa trong hàng đó
        List<WebElement> rows = driver.findElements(By.cssSelector("#productTable tbody tr"));
        for (WebElement row : rows) {
            WebElement nameCell = row.findElement(By.cssSelector(".product-name"));
            if (nameCell.getText().equalsIgnoreCase(name)) {
                WebElement deleteBtn = row.findElement(By.cssSelector(".btn-delete"));
                waitClickable(By.cssSelector(".btn-delete"));
                deleteBtn.click();
                return;
            }
        }
        throw new RuntimeException("Không tìm thấy sản phẩm: " + name);
    }
}
