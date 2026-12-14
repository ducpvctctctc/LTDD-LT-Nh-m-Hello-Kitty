/*
 THU VIEN LA SACH - 02: THEM DU LIEU MAU + ANH BIA
 Chay SAU 01_Tao_CSDL_ThuVienLaSach.sql, tren database moi va trong.
 Chen 8 danh muc va 10 cuon sach; anh duoc luu duoi dang duong dan URL.
 Anh /img/book-01.jpg ... /img/book-10.jpg nam trong thu muc IMG.
 Moi anh la minh hoa goc do AI tao, khong phai anh bia chinh thuc.
 Khong tao bang, khong co tien to schema, khong co SELECT xem du lieu.
 Chi chay 1 lan de tranh trung du lieu.
*/

USE [ThuVienLaSach];
GO

-- 8 DANH MUC: GAN MA CO DINH DE SACH THAM CHIEU DUNG
SET IDENTITY_INSERT Categories ON;
GO
INSERT INTO Categories (CategoryId, CategoryName)
VALUES
    (1, N'Tiểu thuyết'),
    (2, N'Kỹ năng sống'),
    (3, N'Văn học Việt Nam'),
    (4, N'Văn học nước ngoài'),
    (5, N'Khoa học'),
    (6, N'Lịch sử'),
    (7, N'Tâm lý học'),
    (8, N'Phát triển bản thân');
GO
SET IDENTITY_INSERT Categories OFF;
GO

-- 10 SACH MAU: CATEGORYID DUOC GAN O PHAN TREN
INSERT INTO Books (
    CategoryId, Title, Author, Description, CoverUrl,
    RentalPricePerDay, DepositAmount,
    TotalQuantity, AvailableQuantity
)
VALUES
    (1, N'Nhà giả kim', N'Paulo Coelho',
        N'Hành trình theo đuổi ước mơ.', N'/img/book-01.jpg', 10000, 100000, 12, 12),
    (2, N'Đắc nhân tâm', N'Dale Carnegie',
        N'Những bài học về giao tiếp và ứng xử.', N'/img/book-02.jpg', 12000, 100000, 10, 10),
    (3, N'Dế mèn phiêu lưu ký', N'Tô Hoài',
        N'Chuyến phiêu lưu của Dế Mèn.', N'/img/book-03.jpg', 8000, 80000, 15, 15),
    (1, N'Cây cam ngọt của tôi', N'José Mauro de Vasconcelos',
        N'Câu chuyện về tuổi thơ và sự trưởng thành.', N'/img/book-04.jpg', 15000, 100000, 8, 8),
    (8, N'Atomic Habits', N'James Clear',
        N'Phương pháp xây dựng thói quen tốt.', N'/img/book-05.jpg', 15000, 150000, 10, 10),
    (4, N'Không gia đình', N'Hector Malot',
        N'Hành trình tìm kiếm gia đình.', N'/img/book-06.jpg', 12000, 100000, 7, 7),
    (6, N'Sapiens: Lược sử loài người', N'Yuval Noah Harari',
        N'Khám phá lịch sử phát triển loài người.', N'/img/book-07.jpg', 16000, 150000, 9, 9),
    (8, N'Tuổi trẻ đáng giá bao nhiêu?', N'Rosie Nguyễn',
        N'Những chia sẻ về học tập và trưởng thành.', N'/img/book-08.jpg', 10000, 100000, 11, 11),
    (7, N'Tư duy nhanh và chậm', N'Daniel Kahneman',
        N'Cách con người suy nghĩ và ra quyết định.', N'/img/book-09.jpg', 18000, 180000, 6, 6),
    (8, N'Đi tìm lẽ sống', N'Viktor E. Frankl',
        N'Suy ngẫm về ý nghĩa cuộc sống.', N'/img/book-10.jpg', 13000, 100000, 8, 8);
GO

-- Ma khuyen mai mau (khong thanh toan online tu dong)
INSERT INTO DiscountCodes(Code,DiscountType,DiscountValue,StartDate,EndDate,UsageLimit)
VALUES
    ('LASACH10','PERCENT',10,'2026-01-01','2030-12-31',100),
    ('DOCSACH20','AMOUNT',20000,'2026-01-01','2030-12-31',50);
GO

-- 17 TAI KHOAN MAU: 10 KH, 5 NV, 2 AD (CHI KIEM THU NOI BO).
-- Mat khau bam bcrypt. Khong dung tai khoan mau tren he thong cong khai.
-- Goi TaoTaiKhoan de ID tu tang va tao ho so tuong ung.
-- Neu email da co thi bo qua, khong doi mat khau hay du lieu cu.
SET NOCOUNT ON;
DECLARE @UserId VARCHAR(8);

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh01@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 01',
        @Email = N'kh01@lasach.test',
        @PasswordHash = N'$2b$12$WZFFYYp3sqq1AhzESOqTgOwXK5Y6qAt9lyQ3o9Juhhy1.tH8j./Om',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh02@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 02',
        @Email = N'kh02@lasach.test',
        @PasswordHash = N'$2b$12$traIwIAW/.tgOoo0M/QA5eZ77p6loiNU81PVfCNpw6a/adn8S3Gg6',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh03@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 03',
        @Email = N'kh03@lasach.test',
        @PasswordHash = N'$2b$12$.ErsoXzJ.HjQDOr05OUtHujf8x/VLwJ.KShW1cUWyoh2HBycGww1a',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh04@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 04',
        @Email = N'kh04@lasach.test',
        @PasswordHash = N'$2b$12$X5nk0XEs7fvCvddZNtScI.6poMjT7xLLqrL0XTnWRogqZOB2z.hDO',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh05@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 05',
        @Email = N'kh05@lasach.test',
        @PasswordHash = N'$2b$12$dIuUsYGEciQFEkorhAbHYOmmGyWKAwhO3xjWKn4KQqkdS1gxE5SM2',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh06@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 06',
        @Email = N'kh06@lasach.test',
        @PasswordHash = N'$2b$12$0fAiJKuezQAQt.gqtel3IOldoo.u1H8VnwTcrwIq4.zC./WJNFlJS',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh07@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 07',
        @Email = N'kh07@lasach.test',
        @PasswordHash = N'$2b$12$qhaiM06E.RKO7SGh8HIL6eSfi.fRcYdwFZNph86d9XxYn5NuzQLse',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh08@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 08',
        @Email = N'kh08@lasach.test',
        @PasswordHash = N'$2b$12$/XdyiPNsNVOXO/A6bORpWu/KrF5TkKoTqrN25mtyi1v.FYf1jTkpO',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh09@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 09',
        @Email = N'kh09@lasach.test',
        @PasswordHash = N'$2b$12$eVBrVRgKDajhvF61V9mflu9GnDEOypffEkoM.jQA0LUzQEWPTf9Ba',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'kh10@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Khách hàng mẫu 10',
        @Email = N'kh10@lasach.test',
        @PasswordHash = N'$2b$12$ZStl5CkwSAEixSljjj6fse3rFCRsfH1Xm49UHSZtZM/0k6U23lBC2',
        @Role = 'CUSTOMER',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'nv01@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Nhân viên mẫu 01',
        @Email = N'nv01@lasach.test',
        @PasswordHash = N'$2b$12$pdnLIt6Gn9TqwNcRR2cBqeQdMUjT.uxL5bnPb6myCBJIIPAy64Ui.',
        @Role = 'EMPLOYEE',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'nv02@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Nhân viên mẫu 02',
        @Email = N'nv02@lasach.test',
        @PasswordHash = N'$2b$12$w7TKzASYaOoWAvZqV2EYEeEQGasI2ndHJEArOAgdnRo7W.HZzfKDm',
        @Role = 'EMPLOYEE',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'nv03@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Nhân viên mẫu 03',
        @Email = N'nv03@lasach.test',
        @PasswordHash = N'$2b$12$BqXofgxEmImyLOjlKL8luOSE9iVGXrKrDDv6bw/gUxVMHOp/rmjiq',
        @Role = 'EMPLOYEE',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'nv04@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Nhân viên mẫu 04',
        @Email = N'nv04@lasach.test',
        @PasswordHash = N'$2b$12$o52BlAfD5xPs1d3s5jGKhOv8kd7i03T/QtqNmonFqqoTypKflN1hC',
        @Role = 'EMPLOYEE',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'nv05@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Nhân viên mẫu 05',
        @Email = N'nv05@lasach.test',
        @PasswordHash = N'$2b$12$5XGjTHdxYx/3iPuswXIjVeQQRzh/6.kLhgLDc/DxNOZ5t0yrpDqoO',
        @Role = 'EMPLOYEE',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'ad01@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Quản trị viên mẫu 01',
        @Email = N'ad01@lasach.test',
        @PasswordHash = N'$2b$12$KuBbVeY4q.xnEgrB2714w.jjtM5Ri9yKI0pNHEu4OAPb7e/C1Q7au',
        @Role = 'ADMIN',
        @UserId = @UserId OUTPUT;
END;

IF NOT EXISTS (SELECT 1 FROM Users WHERE Email = N'ad02@lasach.test')
BEGIN
    SET @UserId = NULL;
    EXEC TaoTaiKhoan
        @FullName = N'Quản trị viên mẫu 02',
        @Email = N'ad02@lasach.test',
        @PasswordHash = N'$2b$12$cYkTaCPILqRfMp5CizehhO/lA86igChPSVAEYrO8vUydpxT3m5A7y',
        @Role = 'ADMIN',
        @UserId = @UserId OUTPUT;
END;

GO
