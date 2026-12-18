package vn.classic.web.customer;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import vn.classic.service.CatalogService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Chi tiết sản phẩm và đánh giá. */
@WebServlet({"/product"})
public class ProductDetailServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        var product=CatalogService.productDetail(f.id());
        if(product.isEmpty()){res.sendError(404);return null;}
        req.setAttribute("product",product);
        req.setAttribute("reviews",CatalogService.reviews(f.id()));
        view="product";
        return view;
    }
}
