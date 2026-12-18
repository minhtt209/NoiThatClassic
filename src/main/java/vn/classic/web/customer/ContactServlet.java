package vn.classic.web.customer;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import vn.classic.service.BranchService;
import vn.classic.service.ContactService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Thông tin liên hệ và gửi lời nhắn. */
@WebServlet({"/contact"})
public class ContactServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("branches",BranchService.activeBranches());view="contact";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        ContactService.send(f.required("name",100), f.email(true), f.required("message",2000));
        notice(req,"Tin nhắn đã được gửi đến cửa hàng.");
        return next;
    }
}
