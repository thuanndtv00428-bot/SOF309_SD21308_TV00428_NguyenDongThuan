package com.poly.sof309.controllers;

import com.poly.sof309.exception.DuplicateUserException;
import com.poly.sof309.exception.ValidationException;
import com.poly.sof309.model.User;
import com.poly.sof309.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3] UNIT TEST CHO AUTH CONTROLLER / SERVICE
 * Áp dụng: Parameterized Test, Exception Testing, Timeout Testing
 * Dựa trên bộ Test Case trong docs/TEST_CASES.md
 * =========================================================================
 */
@DisplayName("AuthController / AuthService Unit Tests")
public class AuthControllerTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        // Mỗi test case dùng instance mới để tránh phụ thuộc trạng thái
        authService = new AuthService();
    }

    // ==================== LOGIN TESTS ====================

    @Test
    @DisplayName("TC_AUTH_01: Đăng nhập thành công với tài khoản đúng")
    void testLoginSuccess() {
        boolean result = authService.login("admin", "123456");
        assertTrue(result, "Đăng nhập phải thành công với admin/123456");
    }

    @Test
    @DisplayName("TC_AUTH_02: Đăng nhập thất bại khi để trống mật khẩu")
    void testLoginEmptyPassword() {
        assertFalse(authService.login("admin", ""), "Phải fail khi password rỗng");
        assertFalse(authService.login("admin", null), "Phải fail khi password null");
    }

    @Test
    @DisplayName("TC_AUTH_03: Đăng nhập thất bại khi để trống username")
    void testLoginEmptyUsername() {
        assertFalse(authService.login("", "123456"), "Phải fail khi username rỗng");
        assertFalse(authService.login("   ", "123456"), "Phải fail khi username blank");
        assertFalse(authService.login(null, "123456"), "Phải fail khi username null");
    }

    @Test
    @DisplayName("TC_AUTH_04: Đăng nhập thất bại với mật khẩu sai")
    void testLoginWrongPassword() {
        assertFalse(authService.login("admin", "wrongpass"), "Phải fail với password sai");
    }

    @Test
    @DisplayName("TC_AUTH_05: Đăng nhập thất bại với username không tồn tại")
    void testLoginUnknownUser() {
        assertFalse(authService.login("unknown_user", "123456"), "Phải fail với user không tồn tại");
    }

    // ==================== REGISTER VALIDATION - PARAMETERIZED ====================

    @ParameterizedTest(name = "TC_REG Boundary: username=''{0}'' → expectedValid={1}")
    @CsvSource({
            "abcde, true",                          // biên dưới 5 ký tự – hợp lệ
            "abcdefghij1234567890, true",           // biên trên 20 ký tự – hợp lệ
            "abcd, false",                          // 4 ký tự – không hợp lệ
            "abcdefghijklmnopqrstu, false",         // 21 ký tự – không hợp lệ
            "'', false",                            // trống
            "'   ', false"                          // blank
    })
    @DisplayName("TC_REG_02..06: Parameterized – kiểm tra biên độ dài username")
    void testUsernameBoundary(String username, boolean expectedValid) {
        List<String> errors = authService.validateRegister(
                username, "test@poly.edu.vn", "Pass@123", "Pass@123");
        boolean actualValid = errors.stream().noneMatch(e -> e.contains("Username"));
        assertEquals(expectedValid, actualValid,
                "Username '" + username + "' – kỳ vọng valid=" + expectedValid);
    }

    @ParameterizedTest(name = "Password=''{0}'' → expectedValid={1}")
    @CsvSource({
            "Pass@123, true",       // hợp lệ: ≥8 + có ký tự đặc biệt
            "Pass@12, false",       // 7 ký tự – ngắn
            "Password1, false",     // không có ký tự đặc biệt
            "1234567!, true",       // 8 ký tự + đặc biệt
            "'', false"             // trống
    })
    @DisplayName("TC_REG_08..09: Parameterized – kiểm tra validation password")
    void testPasswordValidation(String password, boolean expectedValid) {
        List<String> errors = authService.validateRegister(
                "validuser", "test@poly.edu.vn", password, password);
        boolean actualValid = errors.stream()
                .noneMatch(e -> e.contains("Mật khẩu") || e.contains("password"));
        // Nếu password rỗng, lỗi "không được để trống" cũng thuộc nhóm password
        if (password == null || password.isEmpty()) {
            actualValid = errors.isEmpty();
        }
        assertEquals(expectedValid, actualValid);
    }

    @Test
    @DisplayName("TC_REG_07: Email sai định dạng")
    void testInvalidEmail() {
        List<String> errors = authService.validateRegister(
                "validuser", "abc@", "Pass@123", "Pass@123");
        assertTrue(errors.stream().anyMatch(e -> e.contains("Email")),
                "Phải có lỗi email không đúng định dạng");
    }

    @Test
    @DisplayName("TC_REG_10: Confirm password không khớp")
    void testConfirmPasswordMismatch() {
        List<String> errors = authService.validateRegister(
                "validuser", "test@poly.edu.vn", "Pass@123", "Pass@124");
        assertTrue(errors.stream().anyMatch(e -> e.contains("không khớp")),
                "Phải báo lỗi xác nhận mật khẩu không khớp");
    }

    // ==================== EXCEPTION TESTING ====================

    @Test
    @DisplayName("TC_REG_11: Ném DuplicateUserException khi username đã tồn tại")
    void testRegisterDuplicateUserThrowsException() {
        DuplicateUserException ex = assertThrows(DuplicateUserException.class, () -> {
            authService.register("admin", "admin2@poly.edu.vn", "Pass@123", "Pass@123");
        });
        assertTrue(ex.getMessage().contains("tồn tại") || ex.getMessage().contains("đã tồn tại"),
                "Message phải chứa thông báo username đã tồn tại");
    }

    @Test
    @DisplayName("TC_REG_12: Ném ValidationException khi dữ liệu không hợp lệ")
    void testRegisterValidationThrowsException() {
        ValidationException ex = assertThrows(ValidationException.class, () -> {
            authService.register("ab", "bad", "short", "short");
        });
        assertFalse(ex.getErrors().isEmpty(), "Phải có danh sách lỗi validation");
    }

    @Test
    @DisplayName("TC_REG_01: Đăng ký thành công với dữ liệu hợp lệ")
    void testRegisterSuccess() {
        User user = assertDoesNotThrow(() ->
                authService.register("newuser01", "newuser01@poly.edu.vn", "Pass@123", "Pass@123")
        );
        assertNotNull(user);
        assertEquals("newuser01", user.getUsername());
        // Có thể login ngay sau khi đăng ký
        assertTrue(authService.login("newuser01", "Pass@123"));
    }

    // ==================== TIMEOUT TESTING ====================

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Timeout: Hàm login phải hoàn thành trong 2 giây")
    void testLoginTimeout() {
        // Gọi nhiều lần để đảm bảo không bị treo
        for (int i = 0; i < 100; i++) {
            authService.login("admin", "123456");
        }
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Timeout: Hàm validateRegister phải hoàn thành trong 2 giây")
    void testValidateRegisterTimeout() {
        for (int i = 0; i < 50; i++) {
            authService.validateRegister("user" + i, "u" + i + "@poly.edu.vn", "Pass@123", "Pass@123");
        }
    }
}
