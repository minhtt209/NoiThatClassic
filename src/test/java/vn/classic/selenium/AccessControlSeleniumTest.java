package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

/** Xác minh phân quyền phía server thay vì chỉ kiểm tra việc ẩn menu trên giao diện. */
@DisplayName("Selenium — Phân quyền truy cập")
class AccessControlSeleniumTest extends BaseSeleniumTest {
    @Test @DisplayName("Chưa đăng nhập vào bốn khu vực riêng đều chuyển về đăng nhập")
    void guestsAreRedirectedToLogin() {
        for (String role : new String[]{"customer", "staff", "manager", "admin"}) {
            open(rolePath(role));
            expectPath("/login");
            assertTrue(driver.findElements(By.cssSelector("input[name='role'], .role-tabs")).isEmpty());
            assertNull(java.net.URI.create(driver.getCurrentUrl()).getQuery());
        }
    }

    @Test @DisplayName("Khách hàng vào khu vực Nhân viên, Quản lý hoặc Admin đều bị HTTP 403")
    void customerCannotAccessInternalAreas() throws Exception {
        login("customer");
        for (String path : new String[]{"/staff/orders", "/manager/products", "/admin/accounts"}) {
            assertEquals(403, authenticatedGet(path).statusCode(), "Sai quyền nhưng server chưa từ chối: " + path);
            open(path);
            assertTrue(visible(By.cssSelector("[role='alert']")).getText().contains("không có quyền"));
        }
    }
}
