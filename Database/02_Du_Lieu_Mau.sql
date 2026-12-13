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
