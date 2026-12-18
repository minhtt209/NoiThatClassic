package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn tài khoản đăng nhập, mật khẩu, hồ sơ và phân quyền. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class AccountDAO {
    private AccountDAO() {}

    // PHẦN 1 — VÔ HIỆU PHIÊN: tăng phienBan để phiên cũ không còn khớp khi filter kiểm tra.
    public static int invalidateAllSessions() throws SQLException {
        return Db.update("UPDATE dbo.TaiKhoan SET phienBan=phienBan+1");
    }

    // PHẦN 2 — DỮ LIỆU ĐĂNG NHẬP: ghép tài khoản với tên nhóm quyền và hồ sơ khách hàng.
    // LEFT JOIN giữ lại tài khoản dù một liên kết không có dữ liệu.
    private static final String ACCOUNT_SELECT = """
        SELECT t.*,n.tenNhomQuyen,k.maKhachHang,k.hoTenKH
        FROM dbo.TaiKhoan t LEFT JOIN dbo.NhomQuyen n ON n.maNhomQuyen=t.maNhomQuyen
        LEFT JOIN dbo.KhachHang k ON k.maTaiKhoan=t.maTaiKhoan
        """;

    // Tìm bằng tenDangNhap. Dấu ? nhận username qua PreparedStatement; Map rỗng nếu không thấy.
    public static Map<String, Object> findByUsername(String username) throws SQLException {
        return Db.one(ACCOUNT_SELECT + " WHERE t.tenDangNhap=?", username);
    }

    // Sau khi xác thực mật khẩu cũ, chỉ cập nhật nếu chuỗi băm trong database chưa bị thay đổi.
    public static int upgradePasswordHash(String hash, int accountId, String previousHash) throws SQLException {
        return Db.update("UPDATE dbo.TaiKhoan SET matKhauBam=? WHERE maTaiKhoan=? AND matKhauBam=?", hash, accountId, previousHash);
    }

    // Đọc lại tài khoản theo mã, được dùng khi kiểm tra phiên đăng nhập.
    public static Map<String, Object> findById(int accountId) throws SQLException {
        return Db.one(ACCOUNT_SELECT + " WHERE t.maTaiKhoan=?", accountId);
    }

    // PHẦN 3 — TẠO TÀI KHOẢN: tra mã nhóm quyền theo tên nhóm cho staff hoặc manager.
    public static List<Map<String, Object>> findRole(Connection connection, String roleName) throws SQLException {
        return Db.rows(connection, "SELECT maNhomQuyen FROM dbo.NhomQuyen WHERE tenNhomQuyen=?", roleName);
    }

    // Thêm TaiKhoan; hash đã được service băm, roleId có thể null đối với khách hàng.
    // Db.insert trả mã tự tăng để tạo các hồ sơ liên quan bằng cùng kết nối.
    public static int insert(Connection connection, String username, String hash, Integer roleId, String name, String email, String phone) throws SQLException {
        return Db.insert(connection, """
            INSERT dbo.TaiKhoan(tenDangNhap,matKhauBam,maNhomQuyen,hoTen,email,sdt) VALUES(?,?,?,?,?,?)
            """, username, hash, roleId, name, email, phone);
    }

    // PHẦN 4 — HỒ SƠ VÀ MẬT KHẨU: cập nhật dữ liệu tài khoản theo mã.
    public static int updateProfile(Connection connection, String name, String phone, String email, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET hoTen=?,sdt=?,email=? WHERE maTaiKhoan=?", name, phone, email, accountId);
    }

    public static Map<String, Object> findPasswordHash(int accountId) throws SQLException {
        return Db.one("SELECT matKhauBam FROM dbo.TaiKhoan WHERE maTaiKhoan=?", accountId);
    }

    // Kiểm tra chuỗi băm cũ trong WHERE và tăng phienBan khi đổi mật khẩu thành công.
    public static int changePasswordHash(String hash, int accountId, String previousHash) throws SQLException {
        return Db.update("UPDATE dbo.TaiKhoan SET matKhauBam=?,phienBan=phienBan+1 WHERE maTaiKhoan=? AND matKhauBam=?", hash, accountId, previousHash);
    }

    public static Map<String, Object> findActiveByUsername(String username) throws SQLException {
        return Db.one("SELECT maTaiKhoan FROM dbo.TaiKhoan WHERE tenDangNhap=? AND trangThaiTaiKhoan=1", username);
    }

    public static int resetPasswordHash(Connection connection, String hash, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET matKhauBam=?,phienBan=phienBan+1 WHERE maTaiKhoan=?", hash, accountId);
    }

    // PHẦN 5 — QUẢN TRỊ TÀI KHOẢN: đọc danh sách phù hợp vai trò của người quản trị.
    public static List<Map<String, Object>> listForRole(String role) throws SQLException {
        return Db.rows("""
            SELECT t.maTaiKhoan,t.tenDangNhap,t.hoTen,t.email,t.sdt,t.trangThaiTaiKhoan,t.maNhomQuyen,
                   COALESCE(n.tenNhomQuyen,N'Khách hàng') AS vaiTro,h.maCoSo,h.chucVu,h.ngayVaoLam
            FROM dbo.TaiKhoan t LEFT JOIN dbo.NhomQuyen n ON n.maNhomQuyen=t.maNhomQuyen
            LEFT JOIN dbo.HoSoNhanVien h ON h.maTaiKhoan=t.maTaiKhoan
            WHERE (?='admin' OR n.tenNhomQuyen=N'Nhân viên') ORDER BY t.maTaiKhoan
            """, role);
    }

    public static List<Map<String, Object>> lockById(Connection connection, int accountId) throws SQLException {
        return Db.rows(connection, "SELECT t.*,n.tenNhomQuyen FROM dbo.TaiKhoan t WITH(UPDLOCK,HOLDLOCK) LEFT JOIN dbo.NhomQuyen n ON n.maNhomQuyen=t.maNhomQuyen WHERE t.maTaiKhoan=?", accountId);
    }

    // Khóa/mở tài khoản và tăng phienBan; không xóa bản ghi TaiKhoan.
    public static int toggleActive(Connection connection, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET trangThaiTaiKhoan=1-trangThaiTaiKhoan,phienBan=phienBan+1 WHERE maTaiKhoan=?", accountId);
    }

    // Đổi nhóm quyền và tăng phienBan để yêu cầu các phiên cũ xác thực lại.
    public static int changeRole(Connection connection, String roleName, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET maNhomQuyen=(SELECT maNhomQuyen FROM dbo.NhomQuyen WHERE tenNhomQuyen=?),phienBan=phienBan+1 WHERE maTaiKhoan=?", roleName, accountId);
    }

    public static int updateManagedProfile(Connection connection, String name, String email, String phone, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET hoTen=?,email=?,sdt=? WHERE maTaiKhoan=?", name, email, phone, accountId);
    }

    public static int updateByCustomerId(Connection connection, String name, String phone, String email, int customerId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.TaiKhoan SET hoTen=?,sdt=?,email=? WHERE maTaiKhoan=(SELECT maTaiKhoan FROM dbo.KhachHang WHERE maKhachHang=?)", name, phone, email, customerId);
    }

    public static Map<String, Object> findProfile(int accountId) throws SQLException {
        return Db.one("SELECT hoTen,email,sdt FROM dbo.TaiKhoan WHERE maTaiKhoan=?", accountId);
    }
}
