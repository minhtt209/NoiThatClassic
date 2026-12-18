package vn.classic.web.common;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;

// ĐỌC BIỂU MẪU — Gom việc đọc request và kiểm tra dữ liệu dùng chung.
// Tên tham số phải khớp thuộc tính name của input trong JSP.
public final class Form {
    private final HttpServletRequest request;
    public Form(HttpServletRequest request) { this.request=request; }
    // PHẦN 1 — Đọc chuỗi: null thành rỗng, bỏ khoảng trắng đầu cuối và giới hạn độ dài.
    public String text(String name, int max) {
        String value=request.getParameter(name);
        value=value==null?"":value.strip();
        if (value.length()>max) throw new IllegalArgumentException("Nội dung "+name+" quá dài.");
        return value;
    }
    // Chuỗi bắt buộc: dùng text() rồi báo lỗi nếu người dùng bỏ trống.
    public String required(String name,int max) {
        String value=text(name,max);
        if (value.isBlank()) throw new IllegalArgumentException("Vui lòng điền đầy đủ thông tin bắt buộc.");
        return value;
    }
    // PHẦN 2 — Đọc số nguyên: trống dùng fallback, có dữ liệu phải đúng định dạng và min/max.
    public int number(String name,int fallback,int min,int max) {
        String value=text(name,20);
        if(value.isEmpty()) return fallback;
        try {
            int result=Integer.parseInt(value);
            if(result<min||result>max) throw new NumberFormatException();
            return result;
        }catch(NumberFormatException e){throw new IllegalArgumentException("Giá trị "+name+" không hợp lệ.");}
    }
    public int id() { return number("id",0,1,Integer.MAX_VALUE); }
    // Đọc tiền bằng BigDecimal, kiểm tra không âm và tối đa hai chữ số thập phân.
    public BigDecimal money(String name,BigDecimal fallback) {
        String value=text(name,30);
        if(value.isEmpty() && fallback!=null) return fallback;
        try{
            BigDecimal result=new BigDecimal(value);
            if(result.signum()<0||result.compareTo(new BigDecimal("999999999999"))>0||result.scale()>2)throw new NumberFormatException();
            return result;
        }catch(NumberFormatException e){throw new IllegalArgumentException("Số tiền không hợp lệ.");}
    }
    // PHẦN 3 — Kiểm tra điện thoại theo mẫu hiện tại: 9–15 ký tự thuộc nhóm số và dấu +.
    public String phone() {
        String phone=required("phone",15);
        if(!phone.matches("[0-9+]{9,15}"))throw new IllegalArgumentException("Số điện thoại cần từ 9–15 chữ số.");
        return phone;
    }
    // Kiểm tra mẫu email; required=true nghĩa là không được để trống.
    // Kiểm tra định dạng ở đây chưa xác nhận email có tồn tại hay thuộc người đăng ký.
    public String email(boolean required) {
        String email=required?required("email",150):text("email",150);
        if(!email.isBlank()&&!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        return email;
    }
    // PHẦN 4 — Đọc mật khẩu nguyên văn, kiểm tra độ dài 6–128 ký tự.
    // Lưu ý khi học code: text()/required() có strip(), còn password() giữ khoảng trắng.
    public String password(String name) {
        String value=request.getParameter(name);
        if(value==null||value.length()<6||value.length()>128)throw new IllegalArgumentException("Mật khẩu cần từ 6–128 ký tự.");
        return value;
    }
    // PHẦN 5 — Đọc ngày hoặc dùng ngày mặc định khi tham số trống.
    public LocalDate date(String name,LocalDate fallback) {
        String value=text(name,10);
        try{return value.isEmpty()?fallback:LocalDate.parse(value);}
        catch(Exception e){throw new IllegalArgumentException("Ngày không hợp lệ.");}
    }
    // Checkbox HTML mặc định gửi on khi được chọn; hàm này kiểm tra đúng giá trị đó.
    public boolean checked(String name) { return "on".equals(request.getParameter(name)); }
}
