package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;

import static org.junit.jupiter.api.Assertions.*;

/** Tạo khách QA riêng để không thay đổi giỏ hàng của tài khoản khachhang. */
@DisplayName("Selenium — Giỏ hàng")
class CartSeleniumTest extends BaseSeleniumTest {
    @Test @DisplayName("Thêm sản phẩm, đổi số lượng thành 2 rồi xóa khỏi giỏ hàng")
    void addsUpdatesAndRemovesCartLine() {
        String username = createCustomer();
        login("customer", username, "123456");
        open("/products");
        visible(By.cssSelector(".product-card"));
        var links = driver.findElements(By.cssSelector(".product-card h3 a")).stream()
            .map(e -> e.getAttribute("href")).toList();
        String productName = null;
        for (String link : links) {
            driver.get(link);
            var quantities = driver.findElements(By.cssSelector(".detail-copy input[name='quantity']"));
            if (!quantities.isEmpty() && Integer.parseInt(quantities.getFirst().getDomAttribute("max")) >= 2) {
                productName = visible(By.cssSelector(".detail-copy h1")).getText();
                break;
            }
        }
        assertNotNull(productName, "Cần ít nhất một sản phẩm đang bán có tồn kho từ 2 trở lên.");
        click(By.cssSelector(".detail-copy form button"));
        expectPath("/account/cart");
        assertEquals(productName, visible(By.cssSelector(".cart-line h3")).getText());
        assertEquals("1", driver.findElement(By.name("quantity")).getDomProperty("value"));

        fill("quantity", "2");
        click(By.cssSelector(".cart-line form button"));
        expectPath("/account/cart");
        assertEquals("2", visible(By.name("quantity")).getDomProperty("value"));
        assertEquals(1, driver.findElements(By.cssSelector(".cart-line")).size());

        fill("quantity", "0");
        click(By.cssSelector(".cart-line form button"));
        assertTrue(visible(By.cssSelector(".empty-state")).getText().contains("Giỏ hàng đang trống"));
        assertTrue(driver.findElements(By.cssSelector(".cart-line")).isEmpty());
    }
}
