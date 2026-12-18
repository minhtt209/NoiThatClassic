// [UI-01] PHẦN 1 — Thêm/xóa dòng đơn tại quầy, xác nhận thao tác và in phiếu.
document.addEventListener("click", (event) => {
  const items = document.querySelector("[data-order-items]");
  if (items && event.target.closest("[data-add-item]") && items.children.length < 30) {
    const line = items.firstElementChild.cloneNode(true);
    line.querySelector("select").value = "";
    line.querySelector("input").value = "1";
    items.append(line);
  }
  const remove = event.target.closest("[data-remove-item]");
  if (remove && items && items.children.length > 1) remove.closest(".counter-item").remove();
  const confirmButton = event.target.closest("[data-confirm]");
  if (confirmButton && !window.confirm(confirmButton.dataset.confirm)) {
    event.preventDefault();
  }
  if (event.target.closest("[data-print]")) {
    window.print();
  }
});

// [UI-02] PHẦN 2 — Ghi nhận tồn dự kiến để phát hiện phiếu kiểm kê đã cũ.
const stockSelect = document.querySelector("[data-stock-select]");
const stockExpected = document.querySelector("[data-stock-expected]");
if (stockSelect && stockExpected) {
  stockSelect.addEventListener("change", () => {
    const selectedOption = stockSelect.selectedOptions[0];
    stockExpected.value = selectedOption ? selectedOption.dataset.stock : "0";
  });
}

// [UI-03] PHẦN 3 — Đánh dấu mục menu hiện tại.
const currentPath = location.pathname.replace(/\/$/, "");
document.querySelectorAll(".sidebar a").forEach((link) => {
  const area = currentPath.substring(0, currentPath.lastIndexOf("/") + 1);
  const isOrderList = (currentPath.endsWith("/account") || currentPath.endsWith("/staff")) && link.pathname === currentPath + "/orders";
  const isProductForm = currentPath.endsWith("/manager/product") && link.pathname === area + "products";
  if (link.pathname === currentPath || isOrderList || isProductForm) link.setAttribute("aria-current", "page");
});

// [UI-04] PHẦN 4 — Menu điện thoại và thao tác Escape.
// Menu điều hướng trên điện thoại.
const navToggle = document.querySelector(".nav-toggle");
const mainNavigation = document.querySelector("#main-navigation");
if (navToggle && mainNavigation) {
  navToggle.addEventListener("click", () => {
    const expanded = navToggle.getAttribute("aria-expanded") !== "true";
    navToggle.setAttribute("aria-expanded", String(expanded));
    navToggle.setAttribute("aria-label", expanded ? "Đóng menu điều hướng" : "Mở menu điều hướng");
    mainNavigation.classList.toggle("is-open", expanded);
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && navToggle.getAttribute("aria-expanded") === "true") {
      mainNavigation.classList.remove("is-open");
      navToggle.setAttribute("aria-expanded", "false");
      navToggle.setAttribute("aria-label", "Mở menu điều hướng");
      navToggle.focus();
    }
  });
}

// [UI-05] PHẦN 5 — Bộ lọc trên màn hình nhỏ.
// Thu gọn bộ lọc khi mở danh sách sản phẩm trên màn hình nhỏ.
const catalogFilters = document.querySelector(".catalog-filter-panel");
if (catalogFilters && window.matchMedia("(max-width: 900px)").matches) {
  catalogFilters.open = false;
}

// [UI-06] PHẦN 6 — Hiển thị mật khẩu tại trình duyệt.
// Hiện/ẩn mật khẩu chỉ thay đổi cách hiển thị tại biểu mẫu.
document.querySelectorAll("[data-toggle-password]").forEach((toggle) => {
  toggle.addEventListener("click", () => {
    const input = document.getElementById(toggle.getAttribute("aria-controls"));
    if (!input) return;
    const show = input.type === "password";
    input.type = show ? "text" : "password";
    toggle.setAttribute("aria-pressed", String(show));
    toggle.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
  });
});

// [UI-07] PHẦN 7 — Xử lý ảnh thiếu/lỗi, kể cả lỗi đã xảy ra trước khi script chạy.
// [ANH-03] Ảnh sản phẩm lỗi: giữ khung và thông báo rõ, không thay ảnh thương hiệu.
// Ảnh lỗi từ cache có thể đã phát sự kiện error trước khi script defer chạy.
document.querySelectorAll("img[data-product-image]").forEach((img) => {
  const showMissingImage = () => {
    if (!img.parentNode) return;
    const fallback = document.createElement("span");
    fallback.className = "no-image";
    fallback.setAttribute("role", "img");
    fallback.setAttribute("aria-label", "Đang cập nhật ảnh");
    const icon = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    icon.setAttribute("class", "icon");
    icon.setAttribute("aria-hidden", "true");
    const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
    use.setAttribute("href", img.dataset.fallbackIcon);
    icon.append(use);
    const label = document.createElement("span");
    label.textContent = "Đang cập nhật ảnh";
    fallback.append(icon, label);
    img.replaceWith(fallback);
  };
  img.addEventListener("error", showMissingImage, { once: true });
  if (img.complete && img.naturalWidth === 0) showMissingImage();
});

// [UI-08] PHẦN 8 — Bộ chọn sản phẩm ở trang chủ, hỗ trợ bàn phím.
// Trưng bày sản phẩm trên trang chủ. Chỉ chuyển cách hiển thị dữ liệu đã được server cung cấp.
var showroom = document.querySelector("[data-showroom]");
if (showroom) {
  // Dùng cú pháp ES5 ở phần mới để bộ kiểm tra JavaScript cũ trong Eclipse đọc được.
  var panels = Array.prototype.slice.call(showroom.querySelectorAll("[data-showroom-panel]"));
  var choices = Array.prototype.slice.call(showroom.querySelectorAll("[data-showroom-choice]"));
  var selected = 0;
  var selectProduct = function (index) {
    if (!panels.length) return;
    selected = (index + panels.length) % panels.length;
    panels.forEach(function (panel, panelIndex) {
      var active = panelIndex === selected;
      panel.hidden = !active;
      panel.classList.toggle("is-entering", active);
    });
    choices.forEach(function (choice) {
      choice.setAttribute("aria-pressed", String(choice.dataset.showroomChoice === panels[selected].id));
    });
    showroom.dataset.scene = panels[selected].dataset.scene;
  };
  choices.forEach(function (choice, index) {
    choice.addEventListener("click", function () {
      selectProduct(index);
    });
    choice.addEventListener("keydown", function (event) {
      var nextIndex;
      if (event.key === "Home") {
        nextIndex = 0;
      } else if (event.key === "End") {
        nextIndex = panels.length - 1;
      } else if (event.key === "ArrowRight") {
        nextIndex = selected + 1;
      } else if (event.key === "ArrowLeft") {
        nextIndex = selected - 1;
      } else {
        return;
      }
      event.preventDefault();
      selectProduct(nextIndex);
      if (choices[selected]) {
        choices[selected].focus();
      }
    });
  });
  Array.prototype.forEach.call(showroom.querySelectorAll("[data-showroom-step]"), function (button) {
    button.addEventListener("click", function () {
      selectProduct(selected + Number(button.dataset.showroomStep));
    });
  });
  var preferred = 0;
  panels.forEach(function (panel, index) {
    if (panel.dataset.preferred === "true") preferred = index;
  });
  selectProduct(preferred);
}
