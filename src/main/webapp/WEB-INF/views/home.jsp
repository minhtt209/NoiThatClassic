<%-- TÌM CODE: HomeServlet → service → DAO; giao diện home.jsp. --%>
<%-- Chức năng: Trang chủ và giới thiệu các sản phẩm thật từ database. Chỉ đổi cách trình bày. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%-- [TC-01] PHẦN 1 — Sản phẩm nổi bật và các cảnh trưng bày. --%>
<section class="motion-hero" data-showroom data-scene="0" aria-labelledby="hero-title">
  <div class="showroom-topline"><span>CLASSIC LIVING / ĐỒ ĐẸP, NHÀ VUI.</span><a href="${base}/products">Khám phá ${productCount} thiết kế <span aria-hidden="true">↗</span></a></div>
  <h1 id="hero-title" class="showroom-title">Ở NHÀ.</h1>
  <p class="showroom-tagline">Một góc nhỏ.<br>Một chút riêng bạn.</p>
  <div class="showroom-panels" aria-live="polite" aria-atomic="true">
    <c:set var="showroomStarted" value="false"/>
    <c:forEach items="${showroomProducts}" var="featured" varStatus="scene">
      <c:if test="${not empty featured.hinhAnh}">
        <article class="showroom-panel" id="showroom-${featured.maSanPham}" data-showroom-panel data-scene="${scene.index mod 6}" data-preferred="${featured.tenDanhMuc eq 'Ghế'}" ${showroomStarted ? 'hidden' : ''}>
          <div class="showroom-info"><p class="eyebrow">GỢI Ý CHO TỔ ẤM / <fmt:formatNumber value="${scene.count}" minIntegerDigits="2"/></p><h2><c:out value="${featured.tenSanPham}"/></h2><p class="showroom-description"><c:out value="${featured.moTa}"/></p></div>
          <a class="showroom-object" href="${base}/product?id=${featured.maSanPham}" aria-label='Khám phá <c:out value="${featured.tenSanPham}"/>'>
            <ui:product-image photo="${featured.hinhAnh}" alt="${featured.tenSanPham}" width="800" height="800" loading="eager" priority="${scene.first ? 'high' : 'auto'}"/>
          </a>
          <dl class="showroom-facts"><div><dt>DANH MỤC</dt><dd><c:out value="${featured.tenDanhMuc}"/></dd></div><div><dt>TÌNH TRẠNG</dt><dd><span class="stock-dot ${featured.soLuongTon le 0 ? 'sold-out' : ''}"></span>${featured.soLuongTon gt 0 ? 'Sẵn sàng về nhà' : 'Tạm hết hàng'}</dd></div></dl>
          <div class="showroom-bottom"><div class="showroom-price"><span>Giá sản phẩm</span><strong><fmt:formatNumber value="${featured.giaBan}"/> <small>₫</small></strong></div><a class="button showroom-cta" href="${base}/product?id=${featured.maSanPham}">Khám phá món đồ <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></a></div>
        </article>
        <c:set var="showroomStarted" value="true"/>
      </c:if>
    </c:forEach>
  </div>
  <%-- [TC-02] PHẦN 2 — Các nút chọn sản phẩm, liên kết với app.js qua data-showroom. --%>
<div class="showroom-selector" role="group" aria-label="Chọn món nội thất nổi bật">
    <button class="showroom-arrow" type="button" data-showroom-step="-1" aria-label="Món trước">←</button>
    <div class="showroom-options">
      <c:set var="showroomChoiceStarted" value="false"/>
      <c:forEach items="${showroomProducts}" var="featured" varStatus="scene">
        <c:if test="${not empty featured.hinhAnh}"><button class="showroom-option" type="button" data-showroom-choice="showroom-${featured.maSanPham}" aria-controls="showroom-${featured.maSanPham}" aria-pressed="${not showroomChoiceStarted}" aria-label='Xem <c:out value="${featured.tenSanPham}"/>'><span class="showroom-thumbnail"><ui:product-image photo="${featured.hinhAnh}" alt="" width="100" height="100"/></span><span class="showroom-choice-label"><c:out value="${featured.showroomLabel}"/></span></button><c:set var="showroomChoiceStarted" value="true"/></c:if>
      </c:forEach>
    </div>
    <button class="showroom-arrow" type="button" data-showroom-step="1" aria-label="Món tiếp theo">→</button>
  </div>
  <span class="showroom-caption">CHẠM MỘT THIẾT KẾ. TÌM MỘT CẢM HỨNG.</span>
</section>

<div class="design-strip"><span>THIẾT KẾ CHO MỖI NGÀY</span><span aria-hidden="true">✳</span><p>Đồ vừa gu. Nhà vừa ý.</p><span aria-hidden="true">✳</span><span>CLASSIC LIVING</span></div>

<%-- [TC-03] PHẦN 3 — Danh mục và liên kết tới bộ lọc sản phẩm. --%>
<section class="category-section" aria-labelledby="category-title">
  <div class="section-heading"><div><p class="eyebrow">BẮT ĐẦU TỪ ĐIỀU BẠN THÍCH</p><h2 id="category-title">Nhà bạn.<br>Gu của bạn.</h2></div><a class="text-link" href="${base}/products">Xem mọi thiết kế <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></a></div>
  <nav class="category-gallery" aria-label="Danh mục sản phẩm"><c:forEach items="${categories}" var="d"><c:set var="categoryItem" value="${categoryProducts[d.maDanhMuc]}"/><a class="category-tile" href="${base}/products?category=${d.maDanhMuc}"><span class="category-art"><ui:product-image photo="${categoryItem.hinhAnh}" alt="" width="240" height="240"/></span><span class="category-name"><c:out value="${d.tenDanhMuc}"/><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></span><small>${d.soSanPham} sản phẩm</small></a></c:forEach></nav>
</section>

<%-- [TC-04] PHẦN 4 — Danh sách gợi ý, dùng chung product-card.jspf. --%>
<section class="home-products" id="curated-products" aria-labelledby="curated-title"><div class="section-heading"><div><p class="eyebrow">MỘT CHÚT THAY ĐỔI CHO TỔ ẤM</p><h2 id="curated-title">Món mới.<br>Cảm hứng mới.</h2></div><a class="text-link" href="${base}/products">Khám phá bộ sưu tập <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></a></div><c:set var="curatedCount" value="0"/><div class="product-grid"><c:forEach items="${products}" var="p"><c:if test="${not empty p.hinhAnh and curatedCount lt 6}"><%@ include file="product-card.jspf" %><c:set var="curatedCount" value="${curatedCount + 1}"/></c:if></c:forEach></div></section>

<%-- [TC-05] PHẦN 5 — Ảnh không gian nội thất và nội dung giới thiệu. --%>
<section class="editorial-room" aria-labelledby="story-title"><div class="editorial-image"><img src="${base}/assets/images/home.jpg" alt="Góc phòng khách với sofa, bàn gỗ và cây xanh" width="1400" height="1050" loading="lazy"><span>KHÔNG GIAN SỐNG / CLASSIC LIVING</span></div><div class="editorial-copy"><p class="eyebrow">KHÔNG CHỈ LÀ MỘT MÓN ĐỒ</p><h2 id="story-title">Để mỗi ngày<br>đều muốn<br><em>về nhà.</em></h2><p>Một chiếc ghế cho cuốn sách đang đọc dở. Một chiếc bàn cho bữa tối thật lâu. Chọn điều giản dị, nhưng đúng với bạn.</p><a class="button outline" href="${base}/products">Tìm cảm hứng của bạn <span aria-hidden="true">↗</span></a></div></section>

<%-- [TC-06] PHẦN 6 — Thông tin hỗ trợ mua hàng. --%>
<section class="shopping-notes" aria-label="Mua sắm tại Classic Living"><article><span class="note-icon">01</span><div><h3>Chọn theo cách của bạn</h3><p>Tìm theo danh mục, mức giá và nhu cầu.</p></div></article><article><span class="note-icon">02</span><div><h3>Đặt hàng thật dễ dàng</h3><p>Thanh toán khi nhận hàng với COD.</p></div></article><article><span class="note-icon">03</span><div><h3>Cùng tìm món đồ phù hợp</h3><p><a href="${base}/contact">Trao đổi với cửa hàng ↗</a></p></div></article></section>
<%@ include file="footer.jspf" %>
