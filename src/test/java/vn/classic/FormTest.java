package vn.classic;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import vn.classic.web.common.Form;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** JUnit 5: kiểm tra dữ liệu form thật của website, không cần Tomcat hoặc SQL Server. */
@DisplayName("JUnit 5 — Kiểm tra dữ liệu đăng nhập, đăng ký và sản phẩm")
class FormTest {
    // Request giả chỉ cung cấp tham số; logic được kiểm tra nằm trong lớp Form của web.
    private Form form(Map<String, String> values) {
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
            HttpServletRequest.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getParameter")) return values.get(args[0]);
                throw new UnsupportedOperationException(method.getName());
            });
        return new Form(request);
    }

    @Test @DisplayName("Chuỗi thông thường bỏ khoảng trắng; tham số thiếu thành chuỗi rỗng")
    void trimsTextAndHandlesMissingValues() {
        Form f = form(Map.of("username", "  khachhang  "));
        assertEquals("khachhang", f.required("username", 100));
        assertEquals("", f.text("missing", 100));
        assertThrows(IllegalArgumentException.class, () -> f.text("username", 3));
    }

    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {"   "})
    @DisplayName("Trường bắt buộc không được thiếu, rỗng hoặc toàn khoảng trắng")
    void rejectsBlankRequiredField(String value) {
        Form f = form(value == null ? Map.of() : Map.of("username", value));
        assertThrows(IllegalArgumentException.class, () -> f.required("username", 100));
    }

    @Test @DisplayName("Số lượng chấp nhận hai biên 0 và 999; bỏ trống dùng mặc định")
    void acceptsQuantityBoundaries() {
        assertEquals(0, form(Map.of("quantity", "0")).number("quantity", 1, 0, 999));
        assertEquals(999, form(Map.of("quantity", "999")).number("quantity", 1, 0, 999));
        assertEquals(1, form(Map.of()).number("quantity", 1, 0, 999));
    }

    @ParameterizedTest @ValueSource(strings = {"-1", "1000", "abc", "2147483648"})
    @DisplayName("Số lượng sai định dạng hoặc vượt giới hạn bị từ chối")
    void rejectsInvalidQuantity(String value) {
        assertThrows(IllegalArgumentException.class,
            () -> form(Map.of("quantity", value)).number("quantity", 1, 0, 999));
    }

    @Test @DisplayName("Giá tiền giữ đúng hai chữ số thập phân bằng BigDecimal")
    void acceptsValidPrice() {
        assertEquals(new BigDecimal("1290000.50"), form(Map.of("price", "1290000.50")).money("price", null));
    }

    @ParameterizedTest @ValueSource(strings = {"-1", "1.001", "NaN", "1000000000000"})
    @DisplayName("Giá âm, sai định dạng, quá lớn hoặc quá hai số lẻ bị từ chối")
    void rejectsInvalidPrice(String value) {
        assertThrows(IllegalArgumentException.class, () -> form(Map.of("price", value)).money("price", null));
    }

    @Test @DisplayName("Thông tin email và điện thoại hợp lệ được chấp nhận")
    void acceptsValidContactDetails() {
        Form f = form(Map.of("email", "qa@example.com", "phone", "0901234567"));
        assertEquals("qa@example.com", f.email(true));
        assertEquals("0901234567", f.phone());
    }

    @ParameterizedTest @ValueSource(strings = {"abc", "a@", "a b@example.com"})
    @DisplayName("Email sai định dạng bị từ chối")
    void rejectsInvalidEmail(String value) {
        assertThrows(IllegalArgumentException.class, () -> form(Map.of("email", value)).email(true));
    }

    @ParameterizedTest @ValueSource(strings = {"abcdefghij", "12345678", "1234567890123456"})
    @DisplayName("Điện thoại sai định dạng hoặc sai độ dài bị từ chối")
    void rejectsInvalidPhone(String value) {
        assertThrows(IllegalArgumentException.class, () -> form(Map.of("phone", value)).phone());
    }

    @Test @DisplayName("Mật khẩu được giữ nguyên, kể cả khoảng trắng đầu cuối")
    void preservesPasswordExactly() {
        assertEquals(" 123456 ", form(Map.of("password", " 123456 ")).password("password"));
    }

    @ParameterizedTest @ValueSource(ints = {5, 129})
    @DisplayName("Mật khẩu dưới 6 hoặc trên 128 ký tự bị từ chối")
    void rejectsInvalidPasswordLength(int length) {
        assertThrows(IllegalArgumentException.class,
            () -> form(Map.of("password", "x".repeat(length))).password("password"));
    }
}
