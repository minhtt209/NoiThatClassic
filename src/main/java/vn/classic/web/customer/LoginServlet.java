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
import java.util.*;

/** Chức năng: Đăng nhập chung và tự chuyển tới khu vực theo quyền của tài khoản. */
// ĐĂNG NHẬP — /login nhận yêu cầu mở trang (GET) và gửi biểu mẫu (POST).
// BaseServlet gọi show() cho GET, submit() cho POST.
@WebServlet({"/login"})
public class LoginServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — Chọn giao diện login.jsp để BaseServlet hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="login";
        return view;
    }

    // PHẦN 2 — Nhận biểu mẫu đăng nhập; f đọc và kiểm tra tham số gửi lên.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        // Bước 1: Gọi service tìm tài khoản và kiểm tra mật khẩu.
        // Service trả null nếu tài khoản không hợp lệ hoặc đã bị khóa.
        var account=AccountService.login(f.required("username",100),f.required("password",128));
        if(account==null)throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu chưa đúng, hoặc tài khoản đã bị khóa.");
        // Bước 2: Đổi mã phiên, lưu Account đã xác thực vào session với tên user.
        // Không nhận quyền từ biểu mẫu; account.role() được service đọc từ database.
        // Những request sau dùng session để nhận biết người đang đăng nhập.
        req.changeSessionId();req.getSession().setAttribute("user",account);
        // Bước 3: Tạo lại token bảo vệ biểu mẫu sau khi đăng nhập thành công.
        req.getSession().setAttribute("csrf",UUID.randomUUID().toString());
        // Bước 4: Tự chọn khu vực customer / staff / manager / admin theo quyền thật.
        // BaseServlet nhận đường dẫn trả về rồi thực hiện redirect.
        next=home(account);
        return next;
    }
}
