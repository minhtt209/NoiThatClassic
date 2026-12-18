package vn.classic.service;

import vn.classic.dao.*;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Chức năng: danh mục và tra cứu sản phẩm. */
public final class CatalogService {
    private CatalogService() {}
    // PHẦN 1 — Danh mục và số lượng sản phẩm đang bán.
    public static List<Map<String,Object>> categories() throws SQLException {
        return CategoryDAO.listWithCounts();
    }
    // PHẦN 2 — [SP-02] Tìm kiếm, lọc danh mục/khoảng giá và sắp xếp; SQL nằm ở ProductDAO.search.
    public static List<Map<String,Object>> products(String search, int category, BigDecimal min, BigDecimal max, String sort) throws SQLException {
        return ProductDAO.search(search, category, min, max, sort);
    }
    // PHẦN 3 — Cấu hình cửa hàng đưa vào header/footer.
    public static Map<String,String> settings() throws SQLException {
        Map<String,String> result = new LinkedHashMap<>();
        for (var r : SettingDAO.findAll()) result.put((String)r.get("ten"),(String)r.get("giaTri"));
        return result;
    }

    // PHẦN 4 — [SP-04] Đọc sản phẩm đang bán cho trang chi tiết.
    public static Map<String, Object> productDetail(int productId) throws SQLException {
        return ProductDAO.findPublicById(productId);
    }

    // PHẦN 5 — Đánh giá gắn với sản phẩm.
    public static List<Map<String, Object>> reviews(int productId) throws SQLException {
        return ReviewDAO.findByProduct(productId);
    }

    // PHẦN 6 — Toàn bộ sản phẩm cho trang quản lý, gồm cả sản phẩm đã ngừng bán.
    public static List<Map<String, Object>> managedProducts() throws SQLException {
        return ProductDAO.findAllForManagement();
    }

    // PHẦN 7 — Dữ liệu điền sẵn khi sửa sản phẩm.
    public static Map<String, Object> managedProduct(int productId) throws SQLException {
        return ProductDAO.findById(productId);
    }

    // PHẦN 8 — Danh sách sản phẩm để chọn khi nhập/xuất/kiểm kê.
    public static List<Map<String, Object>> inventoryProducts() throws SQLException {
        return ProductDAO.findAllByName();
    }

    // PHẦN 9 — Tra cứu tồn kho theo từ khóa.
    public static List<Map<String, Object>> stock(String search) throws SQLException {
        return ProductDAO.searchStock(search);
    }
}
