package vn.classic.web.admin;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Quản lý cơ sở cửa hàng. */
@WebServlet({"/admin/branches"})
public class BranchManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("branches",BranchService.list());view="branches";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        int id=f.number("id",0,0,Integer.MAX_VALUE);
        BranchService.save(actor, id, f.required("name",150), f.required("address",255), f.phone(), f.checked("active"));
        notice(req,"Đã lưu cơ sở.");
        return next;
    }
}
