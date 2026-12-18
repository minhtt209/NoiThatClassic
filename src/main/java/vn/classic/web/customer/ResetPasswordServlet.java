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

/** Chức năng: Đặt lại mật khẩu bằng mã khôi phục. */
@WebServlet({"/reset"})
public class ResetPasswordServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="reset-password";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(!f.password("password").equals(f.required("confirm",128)))throw new IllegalArgumentException("Hai mật khẩu chưa trùng nhau.");
        AccountService.resetPassword(f.required("username",100),f.required("code",100),f.password("password"));
        next="/login";notice(req,"Mật khẩu đã được cập nhật.");
        return next;
    }
}
