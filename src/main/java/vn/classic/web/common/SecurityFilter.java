package vn.classic.web.common;

import vn.classic.service.AccountService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import vn.classic.db.Db;
import vn.classic.model.Account;
import vn.classic.service.AccountService;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;

// KIỂM TRA TRƯỚC SERVLET — Filter áp dụng cho các URL của ứng dụng.
// Gộp xử lý UTF-8, session, phân quyền, CSRF và giới hạn tần suất gửi biểu mẫu.
@WebFilter("/*")
public class SecurityFilter implements Filter {
    private record Window(long started,int attempts) {}
    private final Map<String,Window> limits = new ConcurrentHashMap<>();
    @Override public void doFilter(ServletRequest raw, ServletResponse response, FilterChain chain) throws IOException,ServletException {
        HttpServletRequest req=(HttpServletRequest)raw;
        HttpServletResponse res=(HttpServletResponse)response;
        // PHẦN 1 — Dùng UTF-8 cho request và response để xử lý tiếng Việt.
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        // Thiết lập các header bảo vệ cách trình duyệt tải và hiển thị nội dung.
        res.setHeader("X-Content-Type-Options","nosniff");
        res.setHeader("Referrer-Policy","same-origin");
        res.setHeader("X-Frame-Options","DENY");
        res.setHeader("Content-Security-Policy","default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'");
        // PHẦN 2 — Lấy đường dẫn bỏ context path; tài nguyên ảnh/CSS đi tiếp trực tiếp.
        String path=req.getRequestURI().substring(req.getContextPath().length());
        if(path.startsWith("/assets/")||path.startsWith("/media/")) { chain.doFilter(req,res);return; }
        res.setHeader("Cache-Control","no-store");
        // PHẦN 3 — Lấy hoặc tạo session và token csrf cho các biểu mẫu của phiên.
        HttpSession session=req.getSession();
        if(session.getAttribute("csrf")==null)session.setAttribute("csrf",UUID.randomUUID().toString());
        // Điều phối với chức năng khôi phục database để tránh thao tác dữ liệu cùng lúc.
        Lock lock=path.equals("/admin/restore")?Db.MAINTENANCE.writeLock():Db.MAINTENANCE.readLock();
        lock.lock();
        try {
            // PHẦN 4 — Đọc user từ session, kiểm tra lại tài khoản và phienBan trong database.
            // Phiên không còn hợp lệ thì xóa user; phiên hợp lệ cập nhật Account mới nhất.
            Account account=(Account)session.getAttribute("user");
            if(account!=null) {
                account=AccountService.current(account);
                if(account==null){session.removeAttribute("user");}
                else session.setAttribute("user",account);
            }
            // PHẦN 5 — Xác định quyền cần có theo tiền tố URL.
            // Chưa đăng nhập: chuyển tới login. Sai vai trò: HTTP 403. Quyền so sánh chính xác.
            String required=path.startsWith("/admin")?"admin":path.startsWith("/manager")?"manager":
                path.startsWith("/staff")?"staff":path.startsWith("/account")?"customer":null;
            if(required!=null && account==null){res.sendRedirect(req.getContextPath()+"/login");return;}
            if(required!=null && !required.equals(account.role())){res.sendError(403,"Tài khoản không có quyền truy cập khu vực này.");return;}
            // PHẦN 6 — Với POST, đối chiếu token form với token trong session.
            // Thiếu hoặc sai csrf thì dừng request trước khi gọi servlet.
            if(req.getMethod().equals("POST")) {
                String sent=req.getParameter("csrf");
                if(sent==null||!MessageDigest.isEqual(sent.getBytes(StandardCharsets.UTF_8),session.getAttribute("csrf").toString().getBytes(StandardCharsets.UTF_8))){
                    res.sendError(403,"Phiên biểu mẫu đã thay đổi. Tải lại trang và thử lại.");return;
                }
                // Các đường dẫn công khai này còn được giới hạn theo địa chỉ IP và đường dẫn.
                if(Set.of("/login","/forgot","/reset","/register","/contact").contains(path)&&!allowed(req.getRemoteAddr()+path)){
                    res.sendError(429,"Bạn gửi quá nhiều yêu cầu. Vui lòng thử lại sau 15 phút.");return;
                }
            }
            // PHẦN 7 — Đưa Account vào request để servlet dùng, rồi chạy phần tiếp theo của chuỗi filter.
            req.setAttribute("user",account);
            chain.doFilter(req,res);
        // PHẦN 8 — Khi SQL Server lỗi, ghi log và hiển thị trang lỗi kết nối.
        }catch(java.sql.SQLException e){
            req.getServletContext().log("Database request failed",e);
            res.setStatus(503);req.setAttribute("error","Không kết nối được SQL Server. Kiểm tra dịch vụ SQL Server và cấu hình database.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req,res);
        }finally{lock.unlock();}
    }
    // GIỚI HẠN YÊU CẦU — Tối đa 30 POST trong cửa sổ 15 phút cho mỗi khóa IP + URL.
    // Đếm yêu cầu đã qua kiểm tra csrf, bao gồm cả yêu cầu thành công.
    private boolean allowed(String key){
        long now=System.currentTimeMillis();
        if(limits.size()>10000)limits.entrySet().removeIf(e->now-e.getValue().started()>900000);
        Window w=limits.compute(key,(k,old)->old==null||now-old.started()>900000?new Window(now,1):new Window(old.started(),old.attempts()+1));
        return w.attempts()<=30;
    }
}
