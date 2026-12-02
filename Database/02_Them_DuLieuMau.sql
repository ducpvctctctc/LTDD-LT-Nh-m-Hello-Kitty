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
    CategoryId, Title, Author, Description,
    RentalPricePerDay, DepositAmount,
    TotalQuantity, AvailableQuantity
)
VALUES
    (1, N'Nhà giả kim', N'Paulo Coelho',
        N'Hành trình theo đuổi ước mơ.', 10000, 100000, 12, 12),
    (2, N'Đắc nhân tâm', N'Dale Carnegie',
        N'Những bài học về giao tiếp và ứng xử.', 12000, 100000, 10, 10),
    (3, N'Dế mèn phiêu lưu ký', N'Tô Hoài',
        N'Chuyến phiêu lưu của Dế Mèn.', 8000, 80000, 15, 15),
    (1, N'Cây cam ngọt của tôi', N'José Mauro de Vasconcelos',
        N'Câu chuyện về tuổi thơ và sự trưởng thành.', 15000, 100000, 8, 8),
    (8, N'Atomic Habits', N'James Clear',
        N'Phương pháp xây dựng thói quen tốt.', 15000, 150000, 10, 10),
    (4, N'Không gia đình', N'Hector Malot',
        N'Hành trình tìm kiếm gia đình.', 12000, 100000, 7, 7),
    (6, N'Sapiens: Lược sử loài người', N'Yuval Noah Harari',
        N'Khám phá lịch sử phát triển loài người.', 16000, 150000, 9, 9),
    (8, N'Tuổi trẻ đáng giá bao nhiêu?', N'Rosie Nguyễn',
        N'Những chia sẻ về học tập và trưởng thành.', 10000, 100000, 11, 11),
    (7, N'Tư duy nhanh và chậm', N'Daniel Kahneman',
        N'Cách con người suy nghĩ và ra quyết định.', 18000, 180000, 6, 6),
    (8, N'Đi tìm lẽ sống', N'Viktor E. Frankl',
        N'Suy ngẫm về ý nghĩa cuộc sống.', 13000, 100000, 8, 8);
GO
