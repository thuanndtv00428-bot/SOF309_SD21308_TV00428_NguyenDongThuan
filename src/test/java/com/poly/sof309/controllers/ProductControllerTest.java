package com.poly.sof309.controllers;

import com.poly.sof309.exception.DuplicateProductException;
import com.poly.sof309.exception.ValidationException;
import com.poly.sof309.model.Product;
import com.poly.sof309.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3] UNIT TEST CHO PRODUCT CONTROLLER / SERVICE
 * Áp dụng: Parameterized Test, Exception Testing, Timeout Testing
 * Dựa trên bộ Test Case trong docs/TEST_CASES.md
 * =========================================================================
 */
@DisplayName("ProductController / ProductService Unit Tests")
public class ProductControllerTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }

    // ==================== ADD PRODUCT – POSITIVE ====================

    @Test
    @DisplayName("TC_PROD_01: Thêm sản phẩm thành công với dữ liệu hợp lệ")
    void testAddProductSuccess() {
        Product p = productService.add("Bàn phím cơ", 1_500_000, 20);
        assertNotNull(p);
        assertTrue(p.getId() > 0);
        assertEquals("Bàn phím cơ", p.getName());
        assertEquals(1_500_000, p.getPrice());
        assertEquals(20, p.getQuantity());
    }

    // ==================== PARAMETERIZED – BOUNDARY PRICE & QUANTITY ====================

    @ParameterizedTest(name = "price={0}, qty={1} → expectSuccess={2}")
    @CsvSource({
            "0.01, 10, true",       // giá biên dưới hợp lệ
            "100, 0, true",         // số lượng biên dưới hợp lệ (=0)
            "0, 10, false",         // giá = 0 → fail
            "-100, 10, false",      // giá âm → fail
            "100, -1, false",       // số lượng âm → fail
            "25000000, 50, true"    // giá lớn hợp lệ
    })
    @DisplayName("TC_PROD_02..06: Parameterized – kiểm tra biên price & quantity")
    void testPriceQuantityBoundary(double price, int quantity, boolean expectSuccess) {
        if (expectSuccess) {
            Product p = assertDoesNotThrow(() ->
                    productService.add("SP Test " + price + "_" + quantity, price, quantity));
            assertNotNull(p);
        } else {
            assertThrows(ValidationException.class, () ->
                    productService.add("SP Test " + price + "_" + quantity, price, quantity));
        }
    }

    @Test
    @DisplayName("TC_PROD_07: Tên sản phẩm trống → ValidationException")
    void testAddEmptyName() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                productService.add("", 100, 5));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Tên sản phẩm")),
                "Phải có lỗi tên sản phẩm không được để trống");
    }

    @Test
    @DisplayName("TC_PROD_07b: Tên sản phẩm blank → ValidationException")
    void testAddBlankName() {
        assertThrows(ValidationException.class, () ->
                productService.add("   ", 100, 5));
    }

    // ==================== EXCEPTION – DUPLICATE ====================

    @Test
    @DisplayName("TC_PROD_08: Tên sản phẩm trùng → DuplicateProductException")
    void testAddDuplicateNameThrowsException() {
        // "Laptop Dell XPS" đã có sẵn trong constructor
        DuplicateProductException ex = assertThrows(DuplicateProductException.class, () ->
                productService.add("Laptop Dell XPS", 1000, 1));
        assertTrue(ex.getMessage().contains("tồn tại") || ex.getMessage().contains("đã tồn tại"));
    }

    @Test
    @DisplayName("TC_PROD_08b: Tên trùng không phân biệt hoa thường")
    void testAddDuplicateNameCaseInsensitive() {
        assertThrows(DuplicateProductException.class, () ->
                productService.add("laptop dell xps", 1000, 1));
    }

    // ==================== UPDATE ====================

    @Test
    @DisplayName("TC_PROD_09: Cập nhật sản phẩm thành công")
    void testUpdateSuccess() {
        Product original = productService.findAll().get(0);
        long id = original.getId();
        Product updated = productService.update(id, "Laptop Dell XPS Updated", 26_000_000, 8);
        assertEquals(id, updated.getId());
        assertEquals("Laptop Dell XPS Updated", updated.getName());
        assertEquals(26_000_000, updated.getPrice());
        assertEquals(8, updated.getQuantity());
    }

    @Test
    @DisplayName("TC_PROD_10: Cập nhật id không tồn tại → IllegalArgumentException")
    void testUpdateNotFoundThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                productService.update(99999L, "Không tồn tại", 100, 1));
        assertTrue(ex.getMessage().contains("Không tìm thấy"));
    }

    // ==================== DELETE ====================

    @Test
    @DisplayName("TC_PROD_11: Xóa sản phẩm thành công")
    void testDeleteSuccess() {
        Product p = productService.add("Sản phẩm tạm để xóa", 50000, 1);
        long id = p.getId();
        assertDoesNotThrow(() -> productService.delete(id));
        assertNull(productService.findById(id), "Sau khi xóa phải trả về null");
    }

    @Test
    @DisplayName("TC_PROD_12: Xóa id không tồn tại → IllegalArgumentException")
    void testDeleteNotFoundThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                productService.delete(99999L));
        assertTrue(ex.getMessage().contains("Không tìm thấy"));
    }

    // ==================== FIND ====================

    @Test
    @DisplayName("TC_PROD_13: Tìm theo id tồn tại")
    void testFindByIdExists() {
        List<Product> all = productService.findAll();
        assertFalse(all.isEmpty());
        Product found = productService.findById(all.get(0).getId());
        assertNotNull(found);
        assertEquals(all.get(0).getName(), found.getName());
    }

    @Test
    @DisplayName("TC_PROD_14: Tìm theo id không tồn tại → null")
    void testFindByIdNotExists() {
        assertNull(productService.findById(99999L));
    }

    @Test
    @DisplayName("findAll trả về danh sách không rỗng (có dữ liệu khởi tạo)")
    void testFindAll() {
        List<Product> list = productService.findAll();
        assertTrue(list.size() >= 2, "Phải có ít nhất 2 sản phẩm khởi tạo sẵn");
    }

    // ==================== TIMEOUT ====================

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Timeout: Thêm nhiều sản phẩm phải hoàn thành trong 2 giây")
    void testAddManyProductsTimeout() {
        for (int i = 0; i < 50; i++) {
            productService.add("Timeout Product " + i, 1000 + i, i);
        }
    }
}
