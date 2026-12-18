package vn.classic.web.common;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;

/** Chức năng: Đăng xuất và hủy phiên đăng nhập. */
// ĐĂNG XUẤT — Biểu mẫu gửi POST tới /logout; BaseServlet gọi submit().
@WebServlet({"/logout"})
public class LogoutServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        // Hủy toàn bộ session hiện tại, bao gồm user và csrf, rồi về trang chủ.
        // Thao tác này kết thúc phiên; tài khoản trong database vẫn được giữ lại.
        req.getSession().invalidate();redirect(req,res,"/home");return null;
    }
}
