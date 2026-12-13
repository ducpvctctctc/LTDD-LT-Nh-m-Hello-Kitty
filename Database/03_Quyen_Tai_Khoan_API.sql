/*
  Chay SAU khi da tao login SQL Server ten lasach_api bang SSMS.
  Chay bang tai khoan quan tri SQL Server, tren CSDL moi.
  Cap quyen truy van va thuc thi 2 stored procedures cap ID KH/NV/AD.
  Khong nhap mat khau vao file nay, khong co dbo., khong SELECT kiem tra.
*/
USE [ThuVienLaSach];
GO
CREATE USER lasach_api FOR LOGIN lasach_api;
GO
ALTER ROLE db_datareader ADD MEMBER lasach_api;
GO
ALTER ROLE db_datawriter ADD MEMBER lasach_api;
GO
GRANT EXECUTE ON OBJECT::TaoTaiKhoan TO lasach_api;
GO
GRANT EXECUTE ON OBJECT::DangKyKhachHang TO lasach_api;
GO
