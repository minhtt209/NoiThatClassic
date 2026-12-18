package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Khởi tạo trình duyệt, cấu hình, thao tác chung và ảnh minh chứng khi test lỗi. */
@Tag("selenium")
@Execution(ExecutionMode.SAME_THREAD)
public abstract class BaseSeleniumTest {
    private static final Properties CONFIG = loadConfig();
    protected static final String BASE_URL = config("selenium.baseUrl").replaceAll("/+$", "");
    protected WebDriver driver;
    protected WebDriverWait wait;

    private static Properties loadConfig() {
        Properties properties = new Properties();
        try (var stream = BaseSeleniumTest.class.getResourceAsStream("/selenium.properties")) {
            if (stream == null) throw new IllegalStateException("Thiếu src/test/resources/selenium.properties");
            properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
            return properties;
        } catch (java.io.IOException e) { throw new IllegalStateException("Không đọc được cấu hình Selenium", e); }
    }

    protected static String config(String key) { return System.getProperty(key, CONFIG.getProperty(key, "")); }
    protected static String unique(String prefix) { return prefix + UUID.randomUUID().toString().replace("-", ""); }
    protected static String rolePath(String role) { return role.equals("customer") ? "/account" : "/" + role; }
    protected static String roleLabel(String role) {
        return switch (role) { case "customer" -> "Khách hàng"; case "staff" -> "Nhân viên";
            case "manager" -> "Quản lý"; case "admin" -> "Admin"; default -> throw new IllegalArgumentException(role); };
    }

    // PHẦN 1 — Chỉ kiểm tra website đang chạy; bộ test không tự khởi động hay dừng Tomcat.
    @BeforeAll
    static void checkServer() throws Exception {
        HttpResponse<String> response;
        try {
            response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build().send(
                HttpRequest.newBuilder(URI.create(BASE_URL + "/login")).timeout(Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            fail("Chưa truy cập được " + BASE_URL + ". Hãy chạy SQL Server và Tomcat trước; kiểm tra selenium.baseUrl.", e);
            return;
        }
        assertEquals(200, response.statusCode(), "Trang đăng nhập lỗi HTTP " + response.statusCode()
            + ". Kiểm tra URL, kết nối SQL Server và log Tomcat.");
        assertTrue(response.body().contains("name=\"username\""), "URL hiện tại không hiển thị form đăng nhập của NoiThatClassic.");
    }

    // PHẦN 2 — Mỗi ca có trình duyệt/session riêng. Selenium Manager tìm driver phù hợp.
    @BeforeEach
    void openBrowser() {
        boolean headless = Boolean.parseBoolean(config("selenium.headless"));
        switch (config("selenium.browser").toLowerCase(Locale.ROOT)) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1440,1000", "--disable-search-engine-choice-screen");
                options.setExperimentalOption("prefs", Map.of("credentials_enable_service", false,
                    "profile.password_manager_enabled", false, "profile.password_manager_leak_detection", false));
                driver = new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1440,1000");
                driver = new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("selenium.browser chỉ nhận chrome hoặc edge.");
        }
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(config("selenium.timeoutSeconds"))));
    }

    // Chụp trước @AfterEach để trình duyệt vẫn còn mở khi phát hiện ca kiểm thử lỗi.
    @RegisterExtension
    final AfterTestExecutionCallback failureEvidence = context -> {
        if (context.getExecutionException().isEmpty() || driver == null) return;
        try {
            Path folder = Path.of("target", "selenium-failures");
            Files.createDirectories(folder);
            String name = context.getRequiredTestClass().getSimpleName() + "-"
                + context.getRequiredTestMethod().getName() + "-" + System.currentTimeMillis() + ".png";
            Files.write(folder.resolve(name), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            System.err.println("Ảnh lỗi Selenium: " + folder.resolve(name).toAbsolutePath());
        } catch (Exception e) { System.err.println("Không lưu được ảnh lỗi: " + e.getMessage()); }
    };

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            try { driver.quit(); } finally { driver = null; }
        }
    }

    // PHẦN 3 — Dùng explicit wait thay cho Thread.sleep để chờ đúng trạng thái giao diện.
    protected void open(String path) { driver.get(BASE_URL + path); }
    protected WebElement visible(By locator) { return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)); }
    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        // Trang có smooth scroll; cuộn tức thời tới giữa màn hình trước khi click thật.
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center',inline:'nearest',behavior:'instant'});", element);
        wait.until(d -> {
            try { element.click(); return true; }
            catch (ElementClickInterceptedException e) { return false; }
        });
    }
    protected void fill(String name, String value) {
        // Giới hạn vào trường form: trang cũng có <meta name="description"> trong <head>.
        WebElement input = visible(By.cssSelector("input[name='" + name + "'], textarea[name='" + name
            + "'], select[name='" + name + "']"));
        input.clear(); input.sendKeys(value);
    }
    protected void expectPath(String path) {
        wait.until(d -> URI.create(d.getCurrentUrl()).getPath().equals(URI.create(BASE_URL + path).getPath()));
    }
    protected String notice() { return visible(By.cssSelector(".notice[role='status']")).getText(); }
    protected String heading() { return visible(By.cssSelector("main h1")).getText(); }
    protected void submitAuth() { click(By.cssSelector(".auth-panel form button:not([type='button'])")); }

    protected void submitLogin(String username, String password) {
        open("/login");
        fill("username", username); fill("password", password); submitAuth();
    }
    protected void login(String role) { login(role, config("selenium." + role + ".username"), config("selenium." + role + ".password")); }
    protected void login(String role, String username, String password) {
        submitLogin(username, password);
        expectPath(rolePath(role));
        assertEquals(roleLabel(role), visible(By.cssSelector(".sidebar .role-label")).getText());
    }
    protected void logout() {
        click(By.cssSelector(".header-actions form[action$='/logout'] button"));
        expectPath("/home");
        assertTrue(visible(By.cssSelector(".login-link")).isDisplayed());
    }

    // PHẦN 4 — Tài khoản QA mới giúp test giỏ hàng không thay đổi giỏ của tài khoản mẫu.
    protected void submitRegistration(String username, String password, String confirmation) {
        open("/register");
        fill("name", "Khách kiểm thử Selenium"); fill("email", username + "@example.com");
        fill("phone", "0901234567"); fill("username", username);
        fill("password", password); fill("confirm", confirmation); submitAuth();
    }
    protected String createCustomer() {
        String username = unique("qa_");
        submitRegistration(username, "123456", "123456");
        expectPath("/login"); assertTrue(notice().contains("Đăng ký thành công"));
        return username;
    }

    // JDK HttpClient kiểm tra HTTP 403 bằng chính cookie của phiên Selenium hiện tại.
    protected HttpResponse<String> authenticatedGet(String path) throws Exception {
        String cookies = driver.manage().getCookies().stream()
            .map(c -> c.getName() + "=" + c.getValue()).collect(Collectors.joining("; "));
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(BASE_URL + path))
            .timeout(Duration.ofSeconds(10)).header("Cookie", cookies).GET().build(),
            HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
