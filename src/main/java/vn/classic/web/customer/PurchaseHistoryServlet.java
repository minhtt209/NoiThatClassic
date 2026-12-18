package vn.classic.web.customer;

import vn.classic.web.common.BaseServlet;
import vn.classic.web.common.Form;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Lịch sử mua hàng, đánh giá và yêu cầu đổi trả. */
@WebServlet({"/account/history"})
public class PurchaseHistoryServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("purchased",OrderService.purchaseHistory(actor.customerId()));
        req.setAttribute("returns",ManagementService.returns(actor.customerId()));view="history";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(action.equals("review"))OrderService.review(actor,f.number("product",0,1,Integer.MAX_VALUE),f.number("stars",5,1,5),f.text("content",1000));
        else if(action.equals("return"))OrderService.requestReturn(actor,f.id(),f.required("reason",500));
        else throw new IllegalArgumentException("Thao tác không hợp lệ.");
        notice(req,"Đã lưu yêu cầu của bạn.");
        return next;
    }
}
