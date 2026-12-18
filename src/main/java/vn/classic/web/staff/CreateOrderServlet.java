package vn.classic.web.staff;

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

/** Chức năng: Nhân viên tạo đơn hàng tại quầy. */
@WebServlet({"/staff/new-order"})
public class CreateOrderServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    // PHẦN 1 — GET: đọc tham số, lấy dữ liệu từ service và chọn JSP hiển thị.
    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("customers",CustomerService.list());
        req.setAttribute("products",CatalogService.products("",0,BigDecimal.ZERO,new BigDecimal("999999999999"),"name"));
        req.setAttribute("checkoutKey",checkoutKey(req));view="new-order";
        return view;
    }

    // PHẦN 2 — POST: kiểm tra form, gọi nghiệp vụ và chọn URL chuyển về.
    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        String key=f.required("checkoutKey",64);
        if(!key.equals(req.getSession().getAttribute("checkoutKey")))throw new IllegalArgumentException("Biểu mẫu tạo đơn đã hết hiệu lực.");
        String[] products=req.getParameterValues("product"),quantities=req.getParameterValues("quantity");
        if(products==null||quantities==null||products.length!=quantities.length||products.length>30)
            throw new IllegalArgumentException("Danh sách sản phẩm không hợp lệ.");
        List<OrderService.Item> items=new ArrayList<>();
        try{
            for(int i=0;i<products.length;i++)items.add(new OrderService.Item(Integer.parseInt(products[i]),Integer.parseInt(quantities[i])));
        }catch(NumberFormatException e){throw new IllegalArgumentException("Sản phẩm hoặc số lượng không hợp lệ.");}
        int id=OrderService.staffOrder(actor,f.number("customer",0,1,Integer.MAX_VALUE),items,key,f.required("recipient",100),f.phone(),f.required("address",255));
        next="/staff/order?id="+id;
        return next;
    }
}
