package vn.classic.web.admin;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import vn.classic.service.AccountService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Xem nhật ký hoạt động hệ thống. */
@WebServlet({"/admin/logs"})
public class AuditLogServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("logs",AccountService.activityLog());view="logs";
        return view;
    }
}
