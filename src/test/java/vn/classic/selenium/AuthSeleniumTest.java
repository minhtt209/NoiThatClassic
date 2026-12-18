package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;

import static org.junit.jupiter.api.Assertions.*;

/** Đăng nhập chung: tự nhận bốn quyền, bỏ chọn vai trò và chặn giả mạo quyền từ client. */
@DisplayName("Selenium — Đăng nhập, đăng xuất và đăng ký")
class AuthSeleniumTest extends BaseSeleniumTest {
    @ParameterizedTest(name = "Đăng nhập và đăng xuất quyền {0}")
    @ValueSource(strings = {"customer", "staff", "manager", "admin"})
    @DisplayName("Đăng nhập đúng cho bốn nhóm quyền, sau đó đăng xuất")
    void logsInAndOutForEachRole(String role) {
        login(role);
        logout();
        open(rolePath(role));
        expectPath("/login");
    }

    @Test @DisplayName("Đăng nhập sai mật khẩu phải báo lỗi và không tạo phiên")
    void rejectsWrongPassword() {
        submitLogin(config("selenium.customer.username"), unique("wrong_"));
        expectPath("/login");
        assertTrue(notice().contains("Tên đăng nhập hoặc mật khẩu chưa đúng"));
        open("/account"); expectPath("/login");
    }

    @Test @DisplayName("Trang đăng nhập chỉ có form chung, không có tab hay trường chọn quyền")
    void showsUnifiedLoginForm() {
        open("/login");
        assertTrue(driver.findElements(By.cssSelector(".role-tabs, [name='role']")).isEmpty());
        assertTrue(visible(By.name("username")).isDisplayed());
        assertTrue(visible(By.name("password")).isDisplayed());
    }

    @Test @DisplayName("Giả mạo role=admin vẫn đăng nhập đúng quyền khách hàng và bị chặn ở Admin")
    void ignoresClientSuppliedRole() {
        open("/login?role=admin");
        ((JavascriptExecutor)driver).executeScript(
            "const input=document.createElement('input'); input.type='hidden'; input.name='role';"
            + "input.value='admin'; document.querySelector('.auth-panel form').append(input);");
        fill("username", config("selenium.customer.username"));
        fill("password", config("selenium.customer.password"));
        submitAuth();
        expectPath("/account");
        assertEquals("Khách hàng", visible(By.cssSelector(".sidebar .role-label")).getText());
        open("/admin");
        assertTrue(visible(By.cssSelector("[role='alert']")).getText().contains("không có quyền"));
    }

    @Test @DisplayName("Đăng ký khách hàng mới thành công và đăng nhập được")
    void registersCustomer() {
        String username = createCustomer();
        login("customer", username, "123456");
        logout();
    }

    @Test @DisplayName("Đăng ký có mật khẩu nhập lại không khớp phải báo lỗi")
    void rejectsMismatchedPasswords() {
        submitRegistration(unique("qa_mismatch_"), "123456", "654321");
        expectPath("/register");
        assertTrue(notice().contains("Hai mật khẩu chưa trùng nhau"));
    }
}
