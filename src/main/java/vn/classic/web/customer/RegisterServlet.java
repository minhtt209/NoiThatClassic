package vn.classic.web.customer;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Đăng ký tài khoản khách hàng. */
// ĐĂNG KÝ — /register là chức năng tạo tài khoản khách hàng công khai.
@WebServlet({"/register"})
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — Mở giao diện register.jsp khi trình duyệt gửi GET.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="register";
        return view;
    }

    // PHẦN 2 — Xử lý dữ liệu khi người dùng bấm Đăng ký (POST).
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        // Bước 1: Kiểm tra độ dài mật khẩu và so sánh với ô nhập lại.
        // Nếu không trùng, ném lỗi để BaseServlet hiển thị thông báo.
        if(!f.password("password").equals(f.required("confirm",128)))throw new IllegalArgumentException("Hai mật khẩu chưa trùng nhau.");
        // Bước 2: Kiểm tra tên tài khoản, họ tên, điện thoại, email rồi gọi service.
        // Service băm mật khẩu và tạo TaiKhoan, KhachHang, GioHang trong transaction.
        AccountService.register(f.required("username",100),f.password("password"),f.required("name",100),f.phone(),f.email(true));
        // Bước 3: Thành công thì chuyển về đăng nhập và gửi thông báo.
        // Đăng ký ở đây chưa tự động lưu user vào session.
        next="/login";notice(req,"Đăng ký thành công. Bạn có thể đăng nhập.");
        return next;
    }
}
