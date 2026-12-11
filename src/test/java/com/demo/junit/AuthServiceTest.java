package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Dang nhap thanh cong voi tai khoan hop le")
    void testLoginSuccess() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest
    @CsvSource({
            "'', Admin123",
            "admin, ''",
            "admin, SaiPass",
            "khongco, Admin123"
    })
    @DisplayName("TC_JU_02: Dang nhap that bai tra ve null khi rong hoac sai thong tin")
    void testLoginFailReturnsNull(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_03: Dang nhap tai khoan bi khoa nem IllegalStateException")
    void testLoginLockedAccount() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "Abc12, false",
            "Abc123, true",
            "Abc 123, false",
            "abcdef, false",
            "123456, false",
            "A1234567890123456789012345678901, true",
            "A12345678901234567890123456789012, false"
    })
    @DisplayName("TC_JU_04: Kiem tra chinh sach mat khau theo gia tri bien")
    void testIsValidPassword(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05: Dang ky tai khoan moi thanh cong")
    void testRegisterSuccess() {
        User created = authService.register("user_01", "u01@fpt.edu.vn", "Pass123", "Pass123");
        assertNotNull(created);
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @CsvSource({
            "ab, u1@fpt.edu.vn, Pass123, Pass123",
            "user_02, sai-email, Pass123, Pass123",
            "user_03, u3@fpt.edu.vn, Pass123, Khac123",
            "admin, u4@fpt.edu.vn, Pass123, Pass123"
    })
    @DisplayName("TC_JU_06: Dang ky that bai khi vi pham rang buoc hoac trung username")
    void testRegisterInvalid(String username, String email, String pass, String confirm) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, pass, confirm));
    }
}
