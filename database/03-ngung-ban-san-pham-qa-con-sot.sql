-- Sửa đúng dòng kiểm thử xuất hiện trong ảnh báo lỗi, không xóa sản phẩm hay đơn hàng.
-- Chạy thủ công một lần trên NoiThatClassic; không ghép vào migration khởi động.
-- Nếu cần khôi phục: đặt dangBan=1 cho cùng mã/tên sản phẩm sau khi kiểm tra.
USE NoiThatClassic;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
UPDATE dbo.SanPham
SET dangBan=0
OUTPUT deleted.maSanPham, deleted.tenSanPham, deleted.dangBan AS truoc,
       inserted.dangBan AS sau
WHERE maSanPham=24
  AND tenSanPham=N'QA Selenium 514d1a4a09c547d8a5edb7e8b70ec441'
  AND hinhAnh IS NULL
  AND dangBan=1;
COMMIT;
GO
