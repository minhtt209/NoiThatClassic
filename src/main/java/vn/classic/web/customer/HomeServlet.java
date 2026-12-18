package vn.classic.web.customer;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: Trang chủ và sản phẩm nổi bật. */
@WebServlet({"", "/home"})
public class HomeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        var categories = CatalogService.categories();
        var products = CatalogService.products("", 0, BigDecimal.ZERO, new BigDecimal("999999999999"), "new");
        // [TC-01] Chọn ảnh đại diện từ nhiều danh mục; ưu tiên sản phẩm có ảnh.
        // Sản phẩm mới chưa gán ảnh không được làm mất cả cảnh trưng bày của danh mục.
        Map<Object, Map<String, Object>> categoryProducts = new LinkedHashMap<>();
        Map<Object, Map<String, Object>> featured = new LinkedHashMap<>();
        for (var product : products) {
            if (hasPhoto(product) && !categoryProducts.containsKey(product.get("maDanhMuc"))) {
                categoryProducts.put(product.get("maDanhMuc"), product);
                featured.put(product.get("maSanPham"), product);
            }
        }
        for (var product : products) {
            if (featured.size() >= 8) break;
            if (hasPhoto(product)) featured.putIfAbsent(product.get("maSanPham"), product);
        }
        // [TC-02] Danh sách trình chiếu tách khỏi danh mục bán hàng.
        // Thay cảnh giường nhạt màu bằng bàn làm việc có độ tương phản rõ trên nền xanh.
        // Tên, giá, tồn kho và liên kết vẫn lấy từ chính sản phẩm được chọn.
        var desk = products.stream()
            .filter(p -> "Bàn làm việc Aki".equals(p.get("tenSanPham")) && hasPhoto(p))
            .findFirst().orElse(null);
        // Cảnh Bàn cũng cần món tối màu: ảnh Sora trắng bị chìm vào nền xanh nhạt.
        var darkTable = products.stream()
            .filter(p -> "Bàn ăn tròn Nami".equals(p.get("tenSanPham")) && hasPhoto(p))
            .findFirst().orElse(null);
        List<Map<String, Object>> showroomProducts = new ArrayList<>();
        for (var category : categories) {
            boolean replaceBed = "Giường".equals(category.get("tenDanhMuc"));
            var product = replaceBed ? desk : categoryProducts.get(category.get("maDanhMuc"));
            if ("Bàn".equals(category.get("tenDanhMuc")) && darkTable != null) product = darkTable;
            if (product == null || !hasPhoto(product)) continue;
            var scene = new LinkedHashMap<>(product);
            scene.put("showroomLabel", replaceBed ? "Bàn làm việc" : category.get("tenDanhMuc"));
            showroomProducts.add(scene);
        }
        req.setAttribute("categories", categories);
        req.setAttribute("categoryProducts", categoryProducts);
        req.setAttribute("showroomProducts", showroomProducts);
        req.setAttribute("products", featured.values().stream().limit(8).toList());
        req.setAttribute("productCount", products.size());
        return "home";
    }

    private static boolean hasPhoto(Map<String, Object> product) {
        return !Objects.toString(product.get("hinhAnh"), "").isBlank();
    }
}
