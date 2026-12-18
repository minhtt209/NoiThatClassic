package vn.classic.model;

import java.io.Serializable;

// THÔNG TIN PHIÊN ĐĂNG NHẬP — Chỉ giữ thông tin cần dùng trong session; không chứa mật khẩu.
// id: mã tài khoản; username: tên đăng nhập; role: vai trò; displayName: tên hiển thị.
// customerId: mã hồ sơ khách hàng nếu có; version: phiên bản để kiểm tra hiệu lực phiên.
// Java record tự tạo constructor đầy đủ và hàm truy cập; các thành phần không có setter.
public record Account(int id, String username, String role, String displayName, Integer customerId,
                      int version) implements Serializable {
    // PHẦN 1 — Getter dạng get... giúp JSP truy cập các thuộc tính của tài khoản.
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getDisplayName() { return displayName; }
    public Integer getCustomerId() { return customerId; }
    // PHẦN 2 — Đổi mã vai trò trong Java thành tên tiếng Việt dùng trên giao diện.
    public String getRoleLabel() {
        return switch (role) { case "admin" -> "Admin"; case "manager" -> "Quản lý";
            case "staff" -> "Nhân viên"; default -> "Khách hàng"; };
    }
}
