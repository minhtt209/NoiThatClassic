package vn.classic.db;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class Db {
    private static final Properties CONFIG = new Properties();
    public static final ReentrantReadWriteLock MAINTENANCE = new ReentrantReadWriteLock(true);

    // PHẦN 1 — KHỞI TẠO JDBC: nạp cấu hình mặc định, cấu hình ngoài nếu có và SQL Server Driver.
    static {
        try (InputStream in = Db.class.getResourceAsStream("/application.properties")) {
            if (in != null) CONFIG.load(in);
            String local = System.getProperty("classic.config", System.getenv("CLASSIC_CONFIG"));
            if (local != null && !local.isBlank()) {
                try (InputStream external = Files.newInputStream(Path.of(local))) { CONFIG.load(external); }
            }
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }

    private Db() {}

    // Thứ tự đọc cấu hình: thuộc tính JVM, biến môi trường, rồi nội dung tệp properties.
    public static String setting(String key) {
        return System.getProperty(key, System.getenv().getOrDefault(key.toUpperCase(Locale.ROOT).replace('.', '_'),
            CONFIG.getProperty(key, "")));
    }

    // PHẦN 2 — KẾT NỐI: mở kết nối tới database được cấu hình trong db.url.
    public static Connection open() throws SQLException { return connect(setting("db.url")); }

    // Mở kết nối database master cho các tác vụ quản trị database.
    public static Connection master() throws SQLException {
        return connect(setting("db.url").replaceAll("(?i)databaseName=[^;]+", "databaseName=master"));
    }

    // DriverManager tạo kết nối JDBC bằng URL, tên đăng nhập và mật khẩu SQL Server.
    // Đây là tài khoản kết nối database, khác với tài khoản người dùng của website.
    private static Connection connect(String url) throws SQLException {
        Properties options = new Properties();
        options.setProperty("user", setting("db.user"));
        options.setProperty("password", setting("db.password"));
        return DriverManager.getConnection(url, options);
    }

    // PHẦN 3 — TRANSACTION: Work mô tả nhóm thao tác sử dụng cùng một Connection.
    @FunctionalInterface public interface Work<T> { T run(Connection c) throws SQLException; }

    public static <T> T transaction(Work<T> work) throws SQLException {
        try (Connection c = open()) {
            // Chưa chốt riêng từng câu SQL; các thao tác sẽ được chốt cùng nhau.
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                // Tất cả thao tác thành công: chốt thay đổi của transaction.
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                // Có lỗi SQL hoặc lỗi nghiệp vụ: hoàn tác các thay đổi trong transaction rồi ném lại lỗi.
                try { c.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
    }

    // PHẦN 4 — SELECT: biến thể này tự mở/đóng kết nối và trả danh sách bản ghi dạng Map.
    public static List<Map<String,Object>> rows(String sql, Object... args) throws SQLException {
        try (Connection c = open()) { return rows(c, sql, args); }
    }

    // Dùng kết nối của nơi gọi; đóng statement/result set sau khi đọc, giữ kết nối cho transaction.
    public static List<Map<String,Object>> rows(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args); ResultSet r = s.executeQuery()) {
            List<Map<String,Object>> result = new ArrayList<>();
            ResultSetMetaData meta = r.getMetaData();
            while (r.next()) {
                Map<String,Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) row.put(meta.getColumnLabel(i), r.getObject(i));
                result.add(row);
            }
            return result;
        }
    }

    // Lấy bản ghi đầu tiên; trả Map rỗng nếu truy vấn không có dữ liệu.
    public static Map<String,Object> one(String sql, Object... args) throws SQLException {
        var rows = rows(sql, args);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.getFirst();
    }

    // PHẦN 5 — GHI DỮ LIỆU: INSERT/UPDATE/DELETE trả số dòng bị ảnh hưởng.
    public static int update(String sql, Object... args) throws SQLException {
        try (Connection c = open()) { return update(c, sql, args); }
    }

    public static int update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args)) { return s.executeUpdate(); }
    }

    // Thêm dữ liệu và lấy khóa tự tăng. Đăng ký dùng khóa này để nối TaiKhoan với KhachHang.
    public static int insert(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(s, args);
            s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Không lấy được mã dữ liệu vừa tạo.");
                return keys.getInt(1);
            }
        }
    }

    // PHẦN 6 — THAM SỐ SQL: tạo PreparedStatement và gán giá trị vào các dấu hỏi.
    private static PreparedStatement statement(Connection c, String sql, Object[] args) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        try { bind(s, args); return s; }
        catch (SQLException e) { s.close(); throw e; }
    }

    // Tham số SQL đếm từ 1, trong khi mảng Java đếm từ 0 nên dùng i + 1.
    private static void bind(PreparedStatement s, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
    }
}
