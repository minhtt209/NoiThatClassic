# Tìm code theo chức năng

## Các package theo module

Khách vãng lai và khách hàng dùng chung `customer`, theo yêu cầu. URL và phân quyền không đổi.

```text
vn.classic.web
├── customer   Khách vãng lai + khách hàng
├── staff      Nhân viên
├── manager    Quản lý
├── admin      Admin
└── common     Hạ tầng và chức năng dùng chung
```

Trong Eclipse nhấn F5, rồi chọn menu của Project/Package Explorer → Package Presentation → Hierarchical để xem dạng cây thư mục.

### `customer` — Khách vãng lai và khách hàng

- [`HomeServlet.java`](src/main/java/vn/classic/web/customer/HomeServlet.java)
- [`ProductListServlet.java`](src/main/java/vn/classic/web/customer/ProductListServlet.java)
- [`ProductDetailServlet.java`](src/main/java/vn/classic/web/customer/ProductDetailServlet.java)
- [`ContactServlet.java`](src/main/java/vn/classic/web/customer/ContactServlet.java)
- [`LoginServlet.java`](src/main/java/vn/classic/web/customer/LoginServlet.java)
- [`RegisterServlet.java`](src/main/java/vn/classic/web/customer/RegisterServlet.java)
- [`ForgotPasswordServlet.java`](src/main/java/vn/classic/web/customer/ForgotPasswordServlet.java)
- [`ResetPasswordServlet.java`](src/main/java/vn/classic/web/customer/ResetPasswordServlet.java)
- [`AddressServlet.java`](src/main/java/vn/classic/web/customer/AddressServlet.java)
- [`CartServlet.java`](src/main/java/vn/classic/web/customer/CartServlet.java)
- [`CustomerOrdersServlet.java`](src/main/java/vn/classic/web/customer/CustomerOrdersServlet.java)
- [`PurchaseHistoryServlet.java`](src/main/java/vn/classic/web/customer/PurchaseHistoryServlet.java)

### `staff` — Nhân viên

- [`StaffOrdersServlet.java`](src/main/java/vn/classic/web/staff/StaffOrdersServlet.java)
- [`CreateOrderServlet.java`](src/main/java/vn/classic/web/staff/CreateOrderServlet.java)
- [`StockLookupServlet.java`](src/main/java/vn/classic/web/staff/StockLookupServlet.java)

### `manager` — Quản lý

- [`ProductManagementServlet.java`](src/main/java/vn/classic/web/manager/ProductManagementServlet.java)
- [`CustomerManagementServlet.java`](src/main/java/vn/classic/web/manager/CustomerManagementServlet.java)
- [`InventoryServlet.java`](src/main/java/vn/classic/web/manager/InventoryServlet.java)
- [`ReturnManagementServlet.java`](src/main/java/vn/classic/web/manager/ReturnManagementServlet.java)

### `admin` — Admin

- [`AuditLogServlet.java`](src/main/java/vn/classic/web/admin/AuditLogServlet.java)
- [`BranchManagementServlet.java`](src/main/java/vn/classic/web/admin/BranchManagementServlet.java)
- [`DatabaseBackupServlet.java`](src/main/java/vn/classic/web/admin/DatabaseBackupServlet.java)
- [`PasswordRecoveryManagementServlet.java`](src/main/java/vn/classic/web/admin/PasswordRecoveryManagementServlet.java)
- [`StoreSettingsServlet.java`](src/main/java/vn/classic/web/admin/StoreSettingsServlet.java)

### `common` — Hạ tầng và chức năng dùng chung nhiều vai trò

- [`BaseServlet.java`](src/main/java/vn/classic/web/common/BaseServlet.java)
- [`Bootstrap.java`](src/main/java/vn/classic/web/common/Bootstrap.java)
- [`Form.java`](src/main/java/vn/classic/web/common/Form.java)
- [`SecurityFilter.java`](src/main/java/vn/classic/web/common/SecurityFilter.java)
- [`StaticResourcesServlet.java`](src/main/java/vn/classic/web/common/StaticResourcesServlet.java)
- [`LogoutServlet.java`](src/main/java/vn/classic/web/common/LogoutServlet.java)
- [`ProfileServlet.java`](src/main/java/vn/classic/web/common/ProfileServlet.java)
- [`AccountManagementServlet.java`](src/main/java/vn/classic/web/common/AccountManagementServlet.java)
- [`CategoryManagementServlet.java`](src/main/java/vn/classic/web/common/CategoryManagementServlet.java)
- [`MessageManagementServlet.java`](src/main/java/vn/classic/web/common/MessageManagementServlet.java)
- [`OrderDetailServlet.java`](src/main/java/vn/classic/web/common/OrderDetailServlet.java)
- [`RevenueServlet.java`](src/main/java/vn/classic/web/common/RevenueServlet.java)

Các controller phục vụ nhiều vai trò nằm ở `common`: tài khoản (Manager/Admin), danh mục (Manager/Admin), liên hệ đã nhận (Staff/Admin), chi tiết đơn (Customer/Staff), doanh thu (Manager/Admin), hồ sơ và đăng xuất. Phần `customer` chứa cả trang công khai và điểm vào đăng nhập/đăng ký.


Các servlet nằm trong các package con của `src/main/java/vn/classic/web`. Mỗi file có ghi chú chức năng bằng tiếng Việt ở đầu.

`show()` hiển thị màn hình khi truy cập GET. `submit()` xử lý biểu mẫu POST. `BaseServlet` gọi hai hàm này và xử lý thông báo, lỗi, chuyển trang dùng chung.

| Chức năng | File xử lý | Đường dẫn |
| --- | --- | --- |
| Trang chủ và sản phẩm nổi bật | `HomeServlet.java` | `/`, `/home` |
| Danh sách, tìm kiếm và lọc sản phẩm | `ProductListServlet.java` | `/products` |
| Chi tiết sản phẩm và đánh giá | `ProductDetailServlet.java` | `/product` |
| Đăng nhập theo bốn nhóm tài khoản | `LoginServlet.java` | `/login` |
| Đăng ký tài khoản khách hàng | `RegisterServlet.java` | `/register` |
| Gửi yêu cầu quên mật khẩu | `ForgotPasswordServlet.java` | `/forgot` |
| Đặt lại mật khẩu bằng mã khôi phục | `ResetPasswordServlet.java` | `/reset` |
| Đăng xuất và hủy phiên đăng nhập | `LogoutServlet.java` | `/logout` |
| Thông tin liên hệ và gửi lời nhắn | `ContactServlet.java` | `/contact` |
| Hồ sơ cá nhân và đổi mật khẩu | `ProfileServlet.java` | `/profile`, `/account/profile` |
| Thêm, sửa, xóa và chọn địa chỉ mặc định | `AddressServlet.java` | `/account/address` |
| Danh sách đơn hàng của khách hàng | `CustomerOrdersServlet.java` | `/account`, `/account/orders` |
| Giỏ hàng và đặt hàng COD | `CartServlet.java` | `/account/cart` |
| Chi tiết, trạng thái đơn hàng và in phiếu bán hàng | `OrderDetailServlet.java` | `/account/order`, `/staff/order`, `/staff/invoice` |
| Lịch sử mua hàng, đánh giá và yêu cầu đổi trả | `PurchaseHistoryServlet.java` | `/account/history` |
| Nhân viên tìm kiếm và theo dõi đơn hàng | `StaffOrdersServlet.java` | `/staff`, `/staff/orders` |
| Nhân viên tạo đơn hàng tại quầy | `CreateOrderServlet.java` | `/staff/new-order` |
| Nhân viên tra cứu tồn kho | `StockLookupServlet.java` | `/staff/stock` |
| Báo cáo doanh thu, lợi nhuận và tổng quan | `RevenueServlet.java` | `/manager`, `/admin`, `/manager/revenue`, `/admin/revenue` |
| Quản lý sản phẩm và tải ảnh sản phẩm | `ProductManagementServlet.java` | `/manager/products`, `/manager/product` |
| Thêm, sửa và xóa danh mục sản phẩm | `CategoryManagementServlet.java` | `/manager/categories`, `/admin/categories` |
| Nhập kho, xuất kho, kiểm kê và biến động kho | `InventoryServlet.java` | `/manager/inventory` |
| Quản lý hồ sơ và tạo tài khoản khách hàng | `CustomerManagementServlet.java` | `/manager/customers` |
| Quản lý nhân viên, tài khoản và phân quyền | `AccountManagementServlet.java` | `/manager/staff`, `/admin/accounts` |
| Duyệt hoặc từ chối yêu cầu đổi trả | `ReturnManagementServlet.java` | `/manager/returns` |
| Xem và ghi nội dung trả lời liên hệ | `MessageManagementServlet.java` | `/staff/messages`, `/admin/messages` |
| Quản lý cơ sở cửa hàng | `BranchManagementServlet.java` | `/admin/branches` |
| Xem nhật ký hoạt động hệ thống | `AuditLogServlet.java` | `/admin/logs` |
| Cấu hình thông tin cửa hàng | `StoreSettingsServlet.java` | `/admin/settings` |
| Admin cấp mã khôi phục mật khẩu | `PasswordRecoveryManagementServlet.java` | `/admin/recovery` |
| Sao lưu và khôi phục database | `DatabaseBackupServlet.java` | `/admin/backups`, `/admin/restore` |

## Giao diện đăng nhập và tài khoản

Các file nằm trong `src/main/webapp/WEB-INF/views`:

- `login.jsp`: đăng nhập.
- `register.jsp`: đăng ký.
- `forgot-password.jsp`: gửi yêu cầu quên mật khẩu.
- `reset-password.jsp`: đặt lại mật khẩu bằng mã được cấp.

## Các lớp hỗ trợ

- `service/AccountService.java`: nghiệp vụ tài khoản; truy vấn SQL nằm trong `dao/AccountDAO.java` và các DAO liên quan.
- `security/Password.java`: băm và kiểm tra mật khẩu.
- `db/Db.java`: mở kết nối SQL Server và thực hiện truy vấn.
- `web/common/SecurityFilter.java`: kiểm tra phiên đăng nhập, quyền truy cập và CSRF.
- `web/common/StaticResourcesServlet.java`: trả ảnh, font, CSS, JavaScript và xử lý URL không tồn tại.

Ví dụ luồng đăng nhập: `login.jsp` → `LoginServlet.submit()` → `AccountService.login()` → `Db` → SQL Server.

Không còn gom các chức năng vào `StoreServlet.java` và `auth.jsp`.

## DAO

Xem [CAU-TRUC-DAO.md](CAU-TRUC-DAO.md) để tìm các file truy vấn database và tên service mới.


## Mốc chú thích mới để tìm nhanh

Trong Eclipse dùng **Ctrl+H → File Search** để tìm các mã bên dưới; trong một file dùng **Ctrl+F** tìm `PHẦN`.
Các servlet có `PHẦN 1 — GET` và `PHẦN 2 — POST`; service chia theo nghiệp vụ. Comment JSP dùng `<%-- --%>` nên không xuất hiện trên giao diện.

| Mốc | Luồng cần tìm | Giao diện → Servlet → Service → DAO |
| --- | --- | --- |
| `TC-01` đến `TC-06` | Các phần trang chủ | `home.jsp` → `HomeServlet` → `CatalogService` → `ProductDAO`, `CategoryDAO` |
| `SP-01` đến `SP-03` | Tìm/lọc/sắp xếp, danh sách, thẻ sản phẩm | `products.jsp`, `product-card.jspf` → `ProductListServlet` → `CatalogService.products` → `ProductDAO.search` |
| `SP-04`, `SP-05` | Chi tiết và đánh giá | `product.jsp` → `ProductDetailServlet` → `CatalogService` → `ProductDAO`, `ReviewDAO` |
| `QLSP-01` đến `QLSP-03` | Thêm/sửa/ngừng bán, xem và tải ảnh | `product-form.jsp` → `ProductManagementServlet` → `ManagementService.product`, `MediaService` → `ProductDAO` |
| `NV-01` đến `NV-03` | Tạo, xem, sửa, khóa/mở và phân quyền nhân viên | `accounts.jsp` → `AccountManagementServlet` → `ManagementService`, `AccountService` → `AccountDAO`, `EmployeeDAO` |
| `GH-01` đến `GH-03` | Xem/thêm/sửa/xóa giỏ và đặt COD | `cart.jsp` → `CartServlet` → `OrderService` → `CartDAO`, `OrderDAO`, `ProductDAO` |
| `ANH-01` đến `ANH-06` | Đường dẫn, trạng thái thiếu ảnh, xử lý lỗi và ảnh tải lên | `WEB-INF/tags/product-image.tag` → `assets/app.js`, `assets/styles.css` → `StaticResourcesServlet`, `MediaService` |
| `UI-01` đến `UI-08` | Từng nhóm JavaScript | `assets/app.js`: đơn tại quầy, tồn kho, menu, bộ lọc, mật khẩu, ảnh, showroom |
| `CHUNG-01` đến `CHUNG-04` | Khung trang, menu và footer | `header.jspf`, `footer.jspf` |

## Tìm theo module / vai trò

| Module | Các servlet chính | JSP chính |
| --- | --- | --- |
| Khách vãng lai | `HomeServlet`, `ProductListServlet`, `ProductDetailServlet`, `ContactServlet`, các servlet đăng nhập/đăng ký/khôi phục | `home`, `products`, `product`, `contact`, `login`, `register` |
| Khách hàng | `CartServlet`, `CustomerOrdersServlet`, `OrderDetailServlet`, `PurchaseHistoryServlet`, `ProfileServlet`, `AddressServlet` | `cart`, `orders`, `order`, `history`, `profile` |
| Nhân viên | `StaffOrdersServlet`, `CreateOrderServlet`, `StockLookupServlet`, `MessageManagementServlet` | `orders`, `new-order`, `stock`, `messages`, `invoice` |
| Quản lý | `ProductManagementServlet`, `InventoryServlet`, `AccountManagementServlet`, `CustomerManagementServlet`, `ReturnManagementServlet`, `RevenueServlet` | `manage-products`, `product-form`, `inventory`, `accounts`, `customers`, `returns`, `revenue` |
| Admin | `AccountManagementServlet`, `BranchManagementServlet`, `DatabaseBackupServlet`, `AuditLogServlet`, `StoreSettingsServlet`, `PasswordRecoveryManagementServlet` | `accounts`, `branches`, `backups`, `logs`, `settings`, `recovery` |

`service/AccountService.java` xử lý nghiệp vụ tài khoản; SQL nằm trong `dao/AccountDAO.java` và các DAO liên quan.

## Khi ảnh không hiển thị

1. Kiểm tra `SanPham.hinhAnh`. NULL/rỗng nghĩa là sản phẩm chưa được gán ảnh; không phải mọi ô trống đều là lỗi tải ảnh.
2. `product-N.jpg` nằm trong `src/main/webapp/assets/images`; `upload-UUID.jpg/png` được phục vụ qua `/media/` từ `classic-uploads` bên ngoài WAR.
3. Mở form chỉnh sửa sản phẩm để xem ảnh hiện tại và chọn lại JPG/PNG nếu ảnh bị mất. Khi chuyển máy phải mang theo thư mục upload.
4. Các trang dùng chung `ui:product-image`; ảnh thiếu có trạng thái dự phòng, lỗi 404 cũng được xử lý kể cả khi đã xảy ra trước lúc JavaScript chạy.
5. Dữ liệu `QA Selenium ...` là sản phẩm kiểm thử. Sau kiểm thử phải ngừng bán đúng sản phẩm vừa tạo; không gán ảnh một món hàng khác để che trạng thái thiếu ảnh.
