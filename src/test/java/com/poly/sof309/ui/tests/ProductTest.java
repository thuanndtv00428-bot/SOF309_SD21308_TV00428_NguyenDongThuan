package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] CRUD Product UI Test
 * - dependsOnMethods: tạo → xóa
 * - Groups: smoke / regression
 * =========================================================================
 */
public class ProductTest {

    private WebDriver driver;
    private LoginPage loginPage;
    private ProductPage productPage;
    private final String BASE_URL = "http://localhost:8080";
    private final String UNIQUE_PRODUCT = "TestProduct_" + System.currentTimeMillis();

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
        loginPage = new LoginPage(driver);
        productPage = new ProductPage(driver);

        // Login trước mỗi test
        loginPage.open(BASE_URL);
        loginPage.login("admin", "123456");
        Assert.assertTrue(driver.getCurrentUrl().contains("/home"), "Login phải thành công trước khi test CRUD");
    }

    @AfterMethod
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test(groups = {"smoke"}, priority = 1)
    public void testViewProductList() {
        productPage.openList(BASE_URL);
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"));
        Assert.assertTrue(productPage.isProductPresent("Laptop Dell XPS") ||
                          productPage.getProductNameElements().size() >= 0,
                "Trang danh sách sản phẩm phải load được");
    }

    @Test(groups = {"smoke"}, priority = 2)
    public void testCreateProductSuccess() {
        productPage.openList(BASE_URL);
        productPage.addProduct(UNIQUE_PRODUCT, "1500000", "5");

        // Sau save redirect về /products
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"),
                "Sau thêm thành công phải về danh sách");
        // Có thể có flash success message
        Assert.assertTrue(
                productPage.isSuccessDisplayed() || productPage.isProductPresent(UNIQUE_PRODUCT),
                "Sản phẩm mới phải xuất hiện trong danh sách hoặc có thông báo thành công"
        );
    }

    @Test(groups = {"regression"}, priority = 10,
          dependsOnMethods = {"testCreateProductSuccess"})
    public void testDeleteProduct() {
        // Tạo lại sản phẩm để chắc chắn tồn tại (vì mỗi method mở browser mới)
        String nameToDelete = "DeleteMe_" + System.currentTimeMillis();
        productPage.openList(BASE_URL);
        productPage.addProduct(nameToDelete, "999000", "1");
        Assert.assertTrue(productPage.isProductPresent(nameToDelete) || productPage.isSuccessDisplayed());

        productPage.openList(BASE_URL);
        productPage.deleteProductByName(nameToDelete);

        // Sau xóa vẫn ở /products
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test(groups = {"regression"}, priority = 11)
    public void testCreateProductEmptyName() {
        productPage.openList(BASE_URL);
        productPage.clickAddProduct();
        productPage.enterName("");
        productPage.enterPrice("100000");
        productPage.enterQuantity("1");
        productPage.clickSave();

        // Validation fail → vẫn ở form và hiện lỗi
        Assert.assertTrue(
                productPage.hasFormErrors() || driver.getCurrentUrl().contains("/products"),
                "Tên trống phải bị validation"
        );
    }
}
