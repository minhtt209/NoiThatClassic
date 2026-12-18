<%-- TÌM CODE: RegisterServlet → service → DAO; giao diện register.jsp. --%>
<%-- Chức năng: Đăng ký. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout"><div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="900"><p>Mỗi góc nhà,<br>một chút bạn.<small>Chọn những điều khiến bạn<br>muốn trở về nhà mỗi ngày.</small></p></div><section class="auth-panel">

  <%-- ĐĂNG KÝ KHÁCH HÀNG — POST gửi tới /register, được RegisterServlet.submit xử lý. --%>
  <h1>Tạo tài khoản</h1><form method="post" class="stack">
<%-- PHẦN 1 — Token bảo vệ biểu mẫu, SecurityFilter kiểm tra trước khi gọi servlet. --%>
<input type="hidden" name="csrf" value="${sessionScope.csrf}">
<%-- PHẦN 2 — Hồ sơ: họ tên, email và điện thoại; Form kiểm tra lại ở server. --%>
<label>Họ và tên<input name="name" maxlength="100" autocomplete="name" required></label><label>Email<input name="email" type="email" maxlength="150" autocomplete="email" required></label><label>Số điện thoại<input name="phone" type="tel" pattern="[0-9+]{9,15}" maxlength="15" autocomplete="tel" required></label>
<%-- PHẦN 3 — Tên tài khoản: 3–100 ký tự theo pattern; database chặn tên trùng. --%>
<label>Tên đăng nhập<input name="username" pattern="[A-Za-z0-9_.-]{3,100}" maxlength="100" autocomplete="username" required></label>
<%-- PHẦN 4 — Mật khẩu 6–128 ký tự; service băm trước khi lưu. --%>
<label>Mật khẩu<input name="password" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label>
<%-- PHẦN 5 — Xác nhận mật khẩu; servlet so sánh hai ô trước khi tạo tài khoản. --%>
<label>Nhập lại mật khẩu<input name="confirm" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label>
<%-- PHẦN 6 — Gửi form; thành công sẽ chuyển về đăng nhập, chưa tự đăng nhập. --%>
<button>Đăng ký</button></form><a href="${base}/login">Đã có tài khoản? Đăng nhập</a>

</section></div>
<%@ include file="footer.jspf" %>
