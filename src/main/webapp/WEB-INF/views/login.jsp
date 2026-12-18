<%-- TÌM CODE: LoginServlet → service → DAO; giao diện login.jsp. --%>
<%-- Chức năng: Một biểu mẫu đăng nhập chung; server tự xác định vai trò từ database. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout">
  <div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="1000"><p>Về nhà.<br>Về với điều<br>mình yêu.<small>Một không gian dành riêng cho bạn,<br>bắt đầu từ những lựa chọn nhỏ.</small></p></div>
  <section class="auth-panel">
    <p class="eyebrow">CHÀO MỪNG TRỞ LẠI</p><h1>Đăng nhập.</h1><p class="muted">Tiếp tục trải nghiệm tại Classic Living.</p>
    <%-- PHẦN 1 — Gửi POST tới /login; LoginServlet.submit nhận các trường qua tên name. --%>
    <form method="post" class="stack">
      <%-- Token csrf phải khớp session. Vai trò chỉ được đọc từ tài khoản đã xác thực. --%>
      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
      <%-- PHẦN 2 — username dùng tìm TaiKhoan.tenDangNhap; password được service kiểm tra với chuỗi băm. --%>
      <label>Tên đăng nhập<input name="username" maxlength="100" placeholder="Nhập tên tài khoản của bạn" autocomplete="username" required></label>
      <label>Mật khẩu<span class="password-field"><input id="login-password" name="password" type="password" maxlength="128" placeholder="Nhập mật khẩu" autocomplete="current-password" required><button class="password-toggle" type="button" data-toggle-password aria-controls="login-password" aria-label="Hiện mật khẩu" aria-pressed="false"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#eye"/></svg></button></span></label>
      <%-- PHẦN 3 — Liên kết khôi phục và nút gửi biểu mẫu đăng nhập. --%>
      <a class="forgot-link" href="${base}/forgot">Quên mật khẩu?</a>
      <button>Đăng nhập <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></button>
    </form>
    <%-- PHẦN 4 — Mở trang đăng ký khách hàng nếu chưa có tài khoản. --%>
    <p class="muted">Chưa có tài khoản? <a class="text-link" href="${base}/register">Đăng ký ngay</a></p>
  </section>
</div>
<%@ include file="footer.jspf" %>
