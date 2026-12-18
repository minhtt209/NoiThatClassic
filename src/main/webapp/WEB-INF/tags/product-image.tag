<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="photo" required="false" type="java.lang.String" %>
<%@ attribute name="alt" required="false" type="java.lang.String" %>
<%@ attribute name="width" required="true" type="java.lang.Integer" %>
<%@ attribute name="height" required="true" type="java.lang.Integer" %>
<%@ attribute name="loading" required="false" type="java.lang.String" %>
<%@ attribute name="priority" required="false" type="java.lang.String" %>
<%-- [ANH-01] Một nơi ghép URL: ảnh mẫu ở assets/images, ảnh tải lên ở media.
     Dùng cùng tag tại trang chủ, danh sách, chi tiết, giỏ hàng và form quản lý.
     Ảnh có tên nhưng tải thất bại được app.js xử lý; ảnh chưa gán được xử lý ngay bên dưới. --%>
<c:url value="/assets/icons.svg#box" var="fallbackIcon"/>
<c:choose>
  <c:when test="${not empty photo}">
    <%-- Phiên bản ảnh buộc trình duyệt tải lại sau khi thay ảnh chờ, kể cả tên tệp giữ nguyên. --%>
    <c:url value="/${photo.startsWith('upload-') ? 'media' : 'assets/images'}/${photo}" var="imageUrl">
      <c:param name="v" value="photos-v3"/>
    </c:url>
    <img src="<c:out value='${imageUrl}'/>" alt="<c:out value='${alt}'/>"
         width="${width}" height="${height}" loading="${empty loading ? 'lazy' : loading}"
         fetchpriority="${empty priority ? 'auto' : priority}"
         data-product-image data-fallback-icon="<c:out value='${fallbackIcon}'/>">
  </c:when>
  <c:otherwise>
    <%-- [ANH-02] Trạng thái chưa có ảnh: giữ vị trí trong lưới, không gán ảnh của sản phẩm khác. --%>
    <span class="no-image" role="img" aria-label="Đang cập nhật ảnh">
      <svg class="icon" aria-hidden="true"><use href="<c:out value='${fallbackIcon}'/>"/></svg>
      <span>Đang cập nhật ảnh</span>
    </span>
  </c:otherwise>
</c:choose>
