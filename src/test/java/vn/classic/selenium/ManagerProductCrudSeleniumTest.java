package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.*;

/** Chỉ thêm/sửa sản phẩm QA mới; bước cuối ngừng bán theo đúng chức năng hiện có. */
@DisplayName("Selenium — Quản lý sản phẩm")
class ManagerProductCrudSeleniumTest extends BaseSeleniumTest {
    @Test @DisplayName("Quản lý thêm sản phẩm, sửa giá rồi ngừng bán sản phẩm vừa tạo")
    void createsUpdatesAndStopsSellingProduct() throws Throwable {
        login("manager");
        String name = unique("QA Selenium ");
        String editUrl = null;
        Throwable failure = null;
        try {
            open("/manager/product");
            fill("name", name);
            Select categories = new Select(visible(By.name("category")));
            assertFalse(categories.getOptions().isEmpty(), "Cần có ít nhất một danh mục trong database.");
            categories.selectByIndex(0);
            fill("price", "123000"); fill("description", "Mặt hàng do Selenium tạo để kiểm thử.");
            click(By.cssSelector("form.wide-form button"));
            expectPath("/manager/products");
            assertTrue(notice().contains("Đã lưu sản phẩm"));
            WebElement row = productRow(name);
            editUrl = row.findElement(By.cssSelector("a[href*='/manager/product?id=']")).getAttribute("href");
            driver.get(editUrl);
            assertEquals(name, visible(By.name("name")).getDomProperty("value"));

            fill("price", "456000");
            click(By.cssSelector("form.wide-form button"));
            expectPath("/manager/products");
            assertTrue(notice().contains("Đã lưu sản phẩm"));
            driver.get(editUrl);
            assertEquals(0, new java.math.BigDecimal("456000").compareTo(
                new java.math.BigDecimal(visible(By.name("price")).getDomProperty("value"))));
            setInactiveAndSave();
            assertTrue(productRow(name).getText().contains("Ngừng bán"));

            open("/products?q=" + java.net.URLEncoder.encode(name, java.nio.charset.StandardCharsets.UTF_8));
            assertTrue(visible(By.cssSelector(".catalog-results .empty-state")).isDisplayed());
            assertTrue(driver.findElements(By.cssSelector(".catalog-results .product-card")).isEmpty());
        } catch (Throwable e) {
            failure = e;
            throw e;
        } finally {
            // Nếu ca lỗi sau khi thêm, vẫn cố ngừng bán đúng sản phẩm QA vừa tạo.
            if (failure != null) {
                try {
                    if (editUrl == null) {
                        open("/manager/products");
                        editUrl = productRow(name).findElement(By.cssSelector("a[href*='/manager/product?id=']")).getAttribute("href");
                    }
                    driver.get(editUrl); setInactiveAndSave();
                } catch (Exception cleanupError) { failure.addSuppressed(cleanupError); }
            }
        }
    }

    private WebElement productRow(String name) {
        return wait.until(d -> d.findElements(By.cssSelector(".table-wrap tbody tr")).stream()
            .filter(row -> row.findElements(By.tagName("td")).size() > 1
                && row.findElements(By.tagName("td")).get(1).getText().equals(name))
            .findFirst().orElse(null));
    }

    private void setInactiveAndSave() {
        WebElement active = visible(By.name("active"));
        if (active.isSelected()) click(By.name("active"));
        click(By.cssSelector("form.wide-form button"));
        expectPath("/manager/products");
        assertTrue(notice().contains("Đã lưu sản phẩm"));
    }
}
