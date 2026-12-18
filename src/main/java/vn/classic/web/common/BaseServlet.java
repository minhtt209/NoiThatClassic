package vn.classic.web.common;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

/** Hỗ trợ dùng chung: chuẩn bị giao diện, thông báo, chuyển trang và xử lý lỗi. */
public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — Luồng GET dùng chung: chuẩn bị dữ liệu rồi hiển thị JSP.
    @Override
    protected final void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            req.setAttribute("base", req.getContextPath());
            req.setAttribute("path", path);
            req.setAttribute("settings", CatalogService.settings());
            req.setAttribute("statuses", OrderService.STATUSES);
            // Thông báo được giữ tạm qua redirect: đọc từ session, đưa vào request rồi xóa.
            Object notice = req.getSession().getAttribute("notice");
            if (notice != null) {
                req.setAttribute("notice", notice);
                req.getSession().removeAttribute("notice");
            }
            // Gọi show() của servlet chức năng. Ví dụ LoginServlet trả về login.
            // forward chuyển xử lý nội bộ tới /WEB-INF/views/login.jsp trong cùng request.
            String view = show(req, res, new Form(req), (Account) req.getAttribute("user"));
            if (view != null) req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, res);
        } catch (IllegalArgumentException e) {
            renderError(req, res, 400, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Query failed for " + path, e);
            renderError(req, res, 503, "Không đọc được dữ liệu. Kiểm tra kết nối SQL Server hoặc xem nhật ký Tomcat.");
        }
    }

    // PHẦN 2 — Luồng POST dùng chung: đọc form rồi gọi submit() của chức năng.
    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Form f = new Form(req);
        String path = req.getServletPath();
        try {
            // submit() xử lý nghiệp vụ và trả URL tiếp theo; null nghĩa là đã tự xử lý response.
            // redirect yêu cầu trình duyệt gửi request mới, thường là GET sau POST.
            String next = submit(req, res, f, (Account) req.getAttribute("user"), f.text("action", 30));
            if (next != null) redirect(req, res, next);
        // PHẦN 3 — Lỗi kiểm tra dữ liệu: lưu thông báo rồi quay lại form.
        } catch (IllegalArgumentException e) {
            notice(req, e.getMessage());
            redirect(req, res, retry(path, f));
        // Lỗi database: đổi lỗi trùng tên / khóa ngoại thành thông báo dễ hiểu.
        } catch (SQLException e) {
            getServletContext().log("Mutation failed for " + path, e);
            String message = e.getErrorCode() == 2601 || e.getErrorCode() == 2627
                ? "Dữ liệu đã tồn tại. Kiểm tra tên đăng nhập hoặc thao tác vừa gửi."
                : e.getErrorCode() == 547 ? "Dữ liệu đang được sử dụng hoặc thông tin liên kết không hợp lệ."
                : "Không lưu được dữ liệu. Vui lòng tải lại trang và thử lại.";
            notice(req, message);
            redirect(req, res, retry(path, f));
        } catch (Exception e) {
            getServletContext().log("Operation failed for " + path, e);
            notice(req, "Thao tác thất bại. Kiểm tra quyền SQL Server và nhật ký Tomcat.");
            redirect(req, res, "/admin/backups");
        }
    }

    /** Hiển thị màn hình của chức năng. */
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        res.sendError(404);
        return null;
    }

    /** Xử lý dữ liệu được gửi từ biểu mẫu của chức năng. */
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        res.sendError(404);
        return null;
    }

    private String retry(String path, Form f) {
        if (path.equals("/account/address")) return "/account/profile";
        if (path.equals("/admin/restore")) return "/admin/backups";
        if (path.endsWith("/order") || path.equals("/manager/product"))
            return path + "?id=" + f.number("id", 0, 0, Integer.MAX_VALUE);
        return path;
    }

    protected final String checkoutKey(HttpServletRequest req) throws SQLException {
        Object value = req.getSession().getAttribute("checkoutKey");
        boolean used = value != null && OrderService.checkoutKeyUsed(value.toString());
        if (value == null || used) {
            value = UUID.randomUUID().toString();
            req.getSession().setAttribute("checkoutKey", value);
        }
        return value.toString();
    }

    // PHẦN 4 — Chọn trang sau đăng nhập từ vai trò của Account đã được service xác nhận.
    protected final String home(Account account) {
        return switch (account.role()) {
            case "customer" -> "/account";
            case "staff" -> "/staff";
            case "manager" -> "/manager";
            default -> "/admin";
        };
    }

    // PHẦN 5 — Lưu thông báo vào session để request sau có thể đọc được.
    protected final void notice(HttpServletRequest req, String message) {
        req.getSession().setAttribute("notice", message);
    }

    // Ghép context path của ứng dụng để URL vẫn đúng khi chạy dưới /NoiThatClassic.
    protected final void redirect(HttpServletRequest req, HttpServletResponse res, String url) throws IOException {
        res.sendRedirect(req.getContextPath() + url);
    }

    private void renderError(HttpServletRequest req, HttpServletResponse res, int status, String message)
            throws ServletException, IOException {
        res.setStatus(status);
        req.setAttribute("error", message);
        req.setAttribute("base", req.getContextPath());
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
    }
}
