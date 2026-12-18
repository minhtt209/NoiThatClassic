package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Kiểm tra danh sách, tìm kiếm có/không có kết quả và đường dẫn tới chi tiết. */
@DisplayName("Selenium — Tra cứu sản phẩm")
class ProductSeleniumTest extends BaseSeleniumTest {
    private static final By CARDS = By.cssSelector(".catalog-results .product-card");
    private static final By FIRST_NAME = By.cssSelector(".catalog-results .product-card h3 a");

    @Test @DisplayName("Trang sản phẩm hiển thị tên và giá của các mặt hàng")
    void listsProducts() {
        open("/products");
        visible(CARDS);
        var cards = driver.findElements(CARDS);
        assertFalse(cards.isEmpty(), "Cần có ít nhất một sản phẩm đang bán trong database.");
        for (var card : cards) {
            assertFalse(card.findElement(By.cssSelector("h3 a")).getText().isBlank());
            assertFalse(card.findElement(By.cssSelector(".product-price")).getText().isBlank());
        }
    }

    @Test @DisplayName("Tìm theo tên một sản phẩm chỉ trả về các kết quả phù hợp")
    void searchesExistingProduct() {
        open("/products");
        String name = visible(FIRST_NAME).getText();
        fill("q", name);
        submitSearch();
        visible(CARDS);
        var results = driver.findElements(FIRST_NAME);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(e -> e.getText().toLowerCase(Locale.ROOT)
            .contains(name.toLowerCase(Locale.ROOT))));
    }

    @Test @DisplayName("Từ khóa không tồn tại hiển thị trạng thái không có sản phẩm")
    void showsNoResults() {
        open("/products");
        fill("q", unique("no_such_product_"));
        submitSearch();
        assertTrue(visible(By.cssSelector(".catalog-results .empty-state")).getText().contains("Chưa tìm thấy"));
        assertTrue(driver.findElements(CARDS).isEmpty());
    }

    @Test @DisplayName("Bấm sản phẩm mở đúng trang chi tiết và đúng tên mặt hàng")
    void opensCorrectProductDetail() {
        open("/products");
        WebElement link = visible(FIRST_NAME);
        String name = link.getText();
        String url = link.getAttribute("href");
        click(FIRST_NAME);
        expectPath("/product");
        assertEquals(url, driver.getCurrentUrl());
        assertEquals(name, visible(By.cssSelector(".detail-copy h1")).getText());
        assertTrue(visible(By.cssSelector(".detail-price")).isDisplayed());
    }

    private void submitSearch() {
        // Enter là thao tác gửi form thực, ổn định cả khi nút nằm dưới mép màn hình.
        visible(By.cssSelector("form.catalog-filter input[name='q']")).sendKeys(Keys.ENTER);
    }
}
