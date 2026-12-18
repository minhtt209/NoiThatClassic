package vn.classic.web.manager;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: Quản lý sản phẩm và tải ảnh sản phẩm. */
@WebServlet({"/manager/products", "/manager/product"})
@MultipartConfig(maxFileSize=8*1024*1024, maxRequestSize=9*1024*1024)
public class ProductManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String path = req.getServletPath();
        String view;
        switch (path) {
            case "/manager/products" -> {
                req.setAttribute("products",CatalogService.managedProducts());
                req.setAttribute("categories",CatalogService.categories());view="manage-products";
            }
            case "/manager/product" -> {
                int id=f.number("id",0,0,Integer.MAX_VALUE);
                req.setAttribute("product",id==0?Map.of():CatalogService.managedProduct(id));
                req.setAttribute("categories",CatalogService.categories());view="product-form";
            }
            default -> { res.sendError(404); return null; }
        }
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if (!path.equals("/manager/product")) { res.sendError(404); return null; }
        // [QLSP-02] Đọc file mới; null nghĩa là giữ tên ảnh cũ trong trường photo.
        String uploaded=MediaService.save(req.getPart("image"));
        try {
            ManagementService.product(actor,f.number("id",0,0,Integer.MAX_VALUE),f.required("name",150),f.number("category",0,1,Integer.MAX_VALUE),
                f.money("price",null),f.text("description",4000),f.checked("active"),uploaded==null?f.text("photo",255):uploaded);
        // Nếu database không lưu được, dọn file vừa tải lên để không để ảnh mồ côi.
        }catch(Exception e){if(uploaded!=null)MediaService.discard(uploaded);throw e;}
        next="/manager/products";notice(req,"Đã lưu sản phẩm.");
        return next;
    }
}
