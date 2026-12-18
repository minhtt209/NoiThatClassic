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
import java.util.*;

/** Chức năng: Giỏ hàng và đặt hàng COD. */
@WebServlet({"/account/cart"})
public class CartServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        var lines=OrderService.cart(actor.customerId());
        req.setAttribute("cart",lines);req.setAttribute("total",OrderService.total(lines));
        req.setAttribute("addresses",AccountService.checkoutAddresses(actor.customerId()));
        req.setAttribute("checkoutKey",checkoutKey(req));
        view="cart";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(action.equals("checkout")){
            String key=f.required("checkoutKey",64);
            if(!key.equals(req.getSession().getAttribute("checkoutKey")))throw new IllegalArgumentException("Biểu mẫu đặt hàng đã hết hiệu lực. Tải lại giỏ hàng.");
            int id=OrderService.checkout(actor,key,f.required("recipient",100),f.phone(),f.required("address",255));
            next="/account/order?id="+id;notice(req,"Đặt hàng thành công.");
        }else{
            if(!Set.of("add","update").contains(action))throw new IllegalArgumentException("Thao tác giỏ hàng không hợp lệ.");
            OrderService.changeCart(actor,f.number("product",0,1,Integer.MAX_VALUE),f.number("quantity",1,0,999),action.equals("add"));
            notice(req,"Đã cập nhật giỏ hàng.");
        }
        return next;
    }
}
