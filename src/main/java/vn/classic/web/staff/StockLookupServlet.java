package vn.classic.web.staff;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import vn.classic.service.CatalogService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Nhân viên tra cứu tồn kho. */
@WebServlet({"/staff/stock"})
public class StockLookupServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("products",CatalogService.stock(f.text("q",100)));view="stock";
        return view;
    }
}
