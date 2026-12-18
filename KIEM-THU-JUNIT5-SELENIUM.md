# Tự kiểm thử NoiThatClassic bằng JUnit 5 và Selenium

Project dùng JDK 21, JUnit Jupiter 5.10.2 và Selenium Java 4.38.0. Các thư viện kiểm thử có `scope=test` trong `pom.xml`, không đóng vào WAR. Maven tự tải thư viện; không cần chép file JAR thủ công vào WEB-INF/lib.

## Các file kiểm thử

| File trong src/test/java | Chức năng |
| --- | --- |
| vn/classic/PasswordTest.java | Kiểm tra băm mật khẩu và từ chối mật khẩu/chuỗi băm không hợp lệ; đã có trong project |
| vn/classic/FormTest.java | JUnit 5 kiểm tra dữ liệu đầu vào: trường bắt buộc, số lượng, tiền, email, điện thoại và mật khẩu |
| vn/classic/selenium/BaseSeleniumTest.java | Đọc cấu hình, tạo/đóng trình duyệt, đăng nhập, chờ giao diện và chụp ảnh khi test lỗi |
| vn/classic/selenium/AuthSeleniumTest.java | 9 ca: đăng nhập/đăng xuất tự nhận 4 quyền, sai mật khẩu, form chung không chọn quyền, chống giả mạo quyền, đăng ký và xác nhận mật khẩu |
| vn/classic/selenium/ProductSeleniumTest.java | 4 ca về danh sách sản phẩm, tìm có kết quả, tìm không có kết quả và mở chi tiết |
| vn/classic/selenium/CartSeleniumTest.java | 1 ca thêm vào giỏ, cập nhật số lượng thành 2 rồi xóa bằng số lượng 0 |
| vn/classic/selenium/AccessControlSeleniumTest.java | 2 ca kiểm tra chưa đăng nhập và truy cập sai quyền; xác minh HTTP 403 từ server |
| vn/classic/selenium/ManagerProductCrudSeleniumTest.java | 1 ca thêm sản phẩm QA, sửa giá và ngừng bán theo chức năng hiện có |

Tổng bộ Selenium là **17 ca**, tính cả bốn lần chạy của test đăng nhập tham số hóa. Đây là bộ kiểm tra các luồng cơ bản, chưa bao phủ toàn bộ website.

`WorkflowTest.java` có sẵn là kiểm thử nghiệp vụ tích hợp trên database riêng. Hai lệnh dưới đây không bật `classic.integration`, nên bộ đó được bỏ qua. Không thêm thuộc tính này khi chỉ muốn chạy unit test hoặc Selenium.

## Chạy JUnit 5 không cần mở website

Trong PowerShell, mở thư mục project rồi chạy:

```powershell
powershell -ExecutionPolicy Bypass -File .\test.ps1 -Mode unit
```

Hoặc dùng Maven Wrapper:

```powershell
.\mvnw.cmd test
```

Lệnh này chạy `PasswordTest` và `FormTest`. Các test thuộc nhóm `selenium` được loại khỏi build bình thường để không tự mở trình duyệt khi đóng gói web.

## Chạy Selenium trong Eclipse

1. Mở đúng project `D:\JAV102 - Dự án Java 1\NoiThatClassic`.
2. Nhấp phải project → **Maven → Update Project…** → chọn project → **OK**. Đợi Eclipse tải dependency.
3. Đặt JDK 21 trong **Java → Installed JREs**; khởi động SQL Server và chạy website bằng Tomcat 10.1.
4. Mở `http://localhost:8080/NoiThatClassic/login`, kiểm tra trang đăng nhập hoạt động trước.
5. Mở `src/test/resources/selenium.properties`, chỉnh URL/cổng và tài khoản nếu máy bạn dùng cấu hình khác.
6. Chọn project rồi nhấn **F5**. Nhấp phải file **Chay-Selenium-JUnit5.launch** ở thư mục gốc project → **Run As → 1 Chay-Selenium-JUnit5**. Cấu hình này dùng JUnit 5 và chạy cả package Selenium.
7. Xem **Runs / Errors / Failures** trong tab JUnit. `Errors=0` và `Failures=0` với đủ 17 ca nghĩa là lần chạy đó đạt.

Để chạy 24 ca kiểm tra dữ liệu form không cần mở website, nhấp phải **Chay-JUnit5-Form.launch → Run As → 1 Chay-JUnit5-Form**. Muốn chạy lại cấu hình vừa dùng, bấm **Rerun Test** trong tab JUnit.

Máy hiện tại có đường dẫn project chứa tiếng Việt và bộ mã hệ thống Windows-1252. Cấu hình JUnit mặc định có thể báo `ClassNotFoundException` dù đã biên dịch. Hai file `.launch` đi kèm dùng classpath-only JAR và thư mục làm việc `${workspace_loc}` để xử lý lỗi này. Workspace hiện tại là `D:\KIEMTHUAI\workspace-y3`, không chứa dấu. Nếu đổi workspace, hãy dùng đường dẫn không dấu.

Chạy trực tiếp từ file `.launch` như trên. Trong phiên bản Eclipse đang dùng, mở **Run Configurations** rồi bấm **Run/Apply** có thể ghi lại và tắt tùy chọn classpath-only JAR, khiến lỗi đường dẫn xuất hiện lại. Không bật **Use @argfile** trên cấu hình này vì Eclipse có thể báo `Cannot encode argument as file` với đường dẫn tiếng Việt.

Mặc định `selenium.headless=false` để bạn thấy Chrome tự thao tác. Selenium mở profile mới, không dùng các tab/cookie của Chrome bạn đang dùng.

Để đổi URL, trình duyệt hoặc chế độ hiển thị trong Eclipse, sửa **src/test/resources/selenium.properties**, lưu rồi nhấn F5 ở project. Khi chạy Maven, có thể ghi đè bằng các thuộc tính sau:

```text
-Dselenium.baseUrl=http://localhost:8085/NoiThatClassic -Dselenium.browser=chrome -Dselenium.headless=true
```

Tài khoản mặc định: `khachhang`, `nhanvien`, `quanly`, `admin`; mật khẩu mẫu `123456`. Nếu bạn đã đổi mật khẩu, sửa từng dòng `selenium.<role>.password` trong file properties.

## Chạy Selenium bằng PowerShell hoặc Maven

Chạy website trước, rồi mở terminal khác tại thư mục project:

```powershell
powershell -ExecutionPolicy Bypass -File .\test.ps1 -Mode selenium
```

Nếu Tomcat dùng cổng 8085 và muốn chạy không hiện cửa sổ trình duyệt:

```powershell
powershell -ExecutionPolicy Bypass -File .\test.ps1 -Mode selenium -BaseUrl http://localhost:8085/NoiThatClassic -Headless
```

Nếu dùng Edge:

```powershell
powershell -ExecutionPolicy Bypass -File .\test.ps1 -Mode selenium -Browser edge
```

Lệnh Maven tương ứng:

```powershell
.\mvnw.cmd test -Pselenium
.\mvnw.cmd test -Pselenium "-Dselenium.baseUrl=http://localhost:8085/NoiThatClassic" "-Dselenium.headless=true"
```

Không cần bật profile Maven selenium trong Eclipse khi chạy trực tiếp **Run As → JUnit Test**. Profile chỉ dùng để chọn nhóm test khi chạy bằng Maven.

## Dữ liệu và kết quả

- Cần có ít nhất một danh mục, một sản phẩm đang bán và một mặt hàng tồn kho từ 2 trở lên để chạy đủ bộ.
- Test đăng ký và giỏ hàng tạo tài khoản riêng có tiền tố `qa_`; không sử dụng giỏ hàng của tài khoản khách mẫu. Các tài khoản QA vẫn còn trong database sau khi chạy.
- Test quản lý tạo sản phẩm tên `QA Selenium ...`, chỉ sửa giá sản phẩm đó rồi chuyển sang **Ngừng bán**; bản ghi được giữ đúng cách website vận hành. Test không xóa sản phẩm thật, không đặt đơn và không thu tiền.
- Đăng nhập/đăng xuất và thao tác QA có thể tạo nhật ký hoạt động. Khi muốn dữ liệu thử tách biệt hoàn toàn, hãy chạy một bản website kết nối bản sao database rồi đổi `selenium.baseUrl` tới bản đó.
- Báo cáo Maven: `target/surefire-reports/TEST-*.xml` và các file `.txt`. Thư mục này ghi kết quả của lệnh Maven vừa chạy; không cộng nhầm các báo cáo cũ.
- Nếu một phương thức test Selenium lỗi sau khi mở trình duyệt, ảnh minh chứng được lưu trong `target/selenium-failures/` tính từ thư mục làm việc. Với Maven, đó là thư mục project; với hai cấu hình Eclipse đi kèm, đó là thư mục workspace (hiện tại `D:\KIEMTHUAI\workspace-y3\target\selenium-failures`). Eclipse hiển thị nguyên nhân trong **Failure Trace**.

## Xử lý lỗi thường gặp

| Thông báo | Cách xử lý |
| --- | --- |
| Runs 0/0, ClassNotFoundException dù có file class | Dùng file Chay-JUnit5-Form.launch hoặc Chay-Selenium-JUnit5.launch như hướng dẫn; cấu hình mặc định gặp lỗi đường dẫn tiếng Việt trên máy hiện tại |
| Cannot encode argument as file / windows-1252 | Không bật Use @argfile; dùng hai cấu hình .launch đi kèm và workspace có đường dẫn không dấu |
| Chưa truy cập được URL / Connection refused | Khởi động Tomcat, kiểm tra URL/cổng/context path trong selenium.properties |
| Trang đăng nhập lỗi HTTP 503 | Kiểm tra SQL Server và cấu hình database của website, xem Console/log Tomcat |
| Sai mật khẩu hoặc tài khoản đã bị khóa | Thử đăng nhập tay bằng bốn tài khoản rồi cập nhật selenium.properties |
| NoSuchDriver / SessionNotCreated | Cài hoặc cập nhật Chrome/Edge; lần đầu cho Selenium Manager truy cập Internet để lấy driver phù hợp |
| HTTP 429 | Website giới hạn 30 POST/15 phút cho mỗi URL công khai; đợi hết cửa sổ giới hạn trước khi chạy lại nhiều lần |
| Không có sản phẩm/danh mục/tồn kho | Thêm dữ liệu qua website trước khi chạy đủ bộ; test sẽ báo Fail thay vì giả lập kết quả Pass |
| Maven/Eclipse không tìm thấy org.openqa.selenium | Maven → Update Project, kiểm tra Internet; không thêm thư viện JUnit 4 thay cho JUnit 5 |

Tài liệu tham khảo: [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/), [Selenium explicit waits](https://www.selenium.dev/documentation/webdriver/waits/), [JUnit 5 với Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html).
