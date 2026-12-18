<%-- TÌM CODE: CartServlet → service → DAO; giao diện cart.jsp. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Giỏ hàng của bạn</h1><a href="${base}/products">Tiếp tục mua sắm ↗</a></div>
<%-- [GH-01] PHẦN 1 — Giỏ trống hoặc danh sách các dòng hàng. --%>
<c:choose><c:when test="${empty cart}"><div class="empty-state"><h2>Giỏ hàng đang trống</h2><a class="button" href="${base}/products">Tìm món đồ yêu thích</a></div></c:when><c:otherwise>
<div class="checkout-layout"><section class="cart-lines"><c:forEach items="${cart}" var="p"><article class="cart-line"><ui:product-image photo="${p.hinhAnh}" alt="${p.tenSanPham}" width="150" height="150"/><div><h3><c:out value="${p.tenSanPham}"/></h3><p><fmt:formatNumber value="${p.giaBan}"/> ₫ / sản phẩm</p>
<%-- [GH-02] PHẦN 2 — Cập nhật số lượng; nhập 0 là xóa dòng hàng. --%>
<form method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="product" value="${p.maSanPham}"><label>Số lượng<input name="quantity" aria-label='Số lượng <c:out value="${p.tenSanPham}"/>' type="number" min="0" max="999" value="${p.soLuong}" required></label><button class="outline" name="action" value="update">Cập nhật</button></form><small class="muted">Nhập 0 để bỏ khỏi giỏ.</small></div><strong><fmt:formatNumber value="${p.thanhTien}"/> ₫</strong></article></c:forEach></section>

<%-- [GH-03] PHẦN 3 — Thông tin giao hàng, CSRF và khóa chống đặt đơn trùng. --%>
<section class="panel checkout"><h2>Thông tin giao hàng</h2><p class="checkout-total">Tổng cộng <strong><fmt:formatNumber value="${total}"/> ₫</strong></p>
<form method="post" class="stack"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="action" value="checkout"><input type="hidden" name="checkoutKey" value="${checkoutKey}"><label>Người nhận<input name="recipient" maxlength="100" value='<c:out value="${user.displayName}"/>' required></label><label>Số điện thoại<input name="phone" type="tel" pattern="[0-9+]{9,15}" maxlength="15" required></label><label>Địa chỉ giao hàng<input name="address" list="saved-addresses" maxlength="255" value='<c:out value="${empty addresses ? '' : addresses[0].diaChiChiTiet}"/>' required></label><datalist id="saved-addresses"><c:forEach items="${addresses}" var="a"><option value='<c:out value="${a.diaChiChiTiet}"/>'></option></c:forEach></datalist><p class="muted">Thanh toán khi nhận hàng (COD).</p><button>Đặt hàng ↗</button></form></section></div>
</c:otherwise></c:choose>
<%@ include file="footer.jspf" %>
