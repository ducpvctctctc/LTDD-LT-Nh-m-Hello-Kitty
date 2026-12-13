/*
 THU VIEN LA SACH - 01: TAO DATABASE + CAU TRUC
 SQL Server, chay tren SSMS.
 19 bang su dung chung cho CUSTOMER / EMPLOYEE / ADMIN.
 UserId VARCHAR(8): KH000001, NV000001, AD000001, sinh boi SEQUENCE.
 Books.CoverUrl: duong dan URL tuong doi, vi du /img/book-01.jpg.
 BookImages.ImageUrl: duong dan cac anh bo sung neu co.

 FILE NAY CHI TAO DATABASE VA CAU TRUC, KHONG THEM DU LIEU MAU.
 CHAY TREN SQL SERVER CHUA CO DATABASE ThuVienLaSach.
 KHONG VIET TIEN TO SCHEMA VA KHONG CO LENH SELECT KIEM TRA.
*/

USE [master];
GO
CREATE DATABASE [ThuVienLaSach];
GO
USE [ThuVienLaSach];
GO

-- 01. TAI KHOAN DUNG CHUNG (CUSTOMER / EMPLOYEE / ADMIN)
CREATE TABLE Users (
    UserId VARCHAR(8) NOT NULL CONSTRAINT PK_Users PRIMARY KEY,
    FullName NVARCHAR(100) NOT NULL,
    Email NVARCHAR(254) NOT NULL,
    PasswordHash NVARCHAR(255) NOT NULL,
    Phone VARCHAR(15) NULL,
    Role VARCHAR(20) NOT NULL,
    IsActive BIT NOT NULL CONSTRAINT DF_Users_IsActive DEFAULT(1),
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Users_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT UQ_Users_Email UNIQUE (Email),
    CONSTRAINT CK_Users_Role CHECK (Role IN ('CUSTOMER','EMPLOYEE','ADMIN')),
    CONSTRAINT CK_Users_MaTheoVaiTro CHECK (
        LEN(UserId)=8
        AND SUBSTRING(UserId,3,6) COLLATE Latin1_General_BIN2 NOT LIKE '%[^0-9]%'
        AND (
            (Role='CUSTOMER' AND LEFT(UserId,2)='KH') OR
            (Role='EMPLOYEE' AND LEFT(UserId,2)='NV') OR
            (Role='ADMIN'    AND LEFT(UserId,2)='AD')
        )
    )
);
GO

-- 02. HO SO KHACH HANG
CREATE TABLE CustomerProfiles (
    UserId VARCHAR(8) NOT NULL CONSTRAINT PK_CustomerProfiles PRIMARY KEY,
    Address NVARCHAR(300) NULL,
    LoyaltyPoints INT NOT NULL CONSTRAINT DF_CustomerProfiles_Points DEFAULT(0),
    CONSTRAINT FK_CustomerProfiles_Users FOREIGN KEY (UserId) REFERENCES Users(UserId),
    CONSTRAINT CK_CustomerProfiles_Points CHECK (LoyaltyPoints >= 0),
    CONSTRAINT CK_CustomerProfiles_Prefix CHECK (LEFT(UserId,2)='KH')
);
GO

-- 03. HO SO NHAN VIEN
CREATE TABLE EmployeeProfiles (
    UserId VARCHAR(8) NOT NULL CONSTRAINT PK_EmployeeProfiles PRIMARY KEY,
    EmployeeCode VARCHAR(30) NOT NULL,
    Position NVARCHAR(100) NOT NULL,
    HireDate DATE NOT NULL CONSTRAINT DF_EmployeeProfiles_HireDate DEFAULT(CONVERT(DATE,GETDATE())),
    CONSTRAINT UQ_EmployeeProfiles_EmployeeCode UNIQUE (EmployeeCode),
    CONSTRAINT FK_EmployeeProfiles_Users FOREIGN KEY (UserId) REFERENCES Users(UserId),
    CONSTRAINT CK_EmployeeProfiles_Prefix CHECK (LEFT(UserId,2)='NV')
);
GO

-- 04. MA KHOI PHUC MAT KHAU
CREATE TABLE PasswordResetCodes (
    UserId VARCHAR(8) NOT NULL CONSTRAINT PK_PasswordResetCodes PRIMARY KEY,
    CodeHash CHAR(64) NOT NULL,
    ExpiresAt DATETIME2 NOT NULL,
    Attempts INT NOT NULL CONSTRAINT DF_Reset_Attempts DEFAULT(0),
    CONSTRAINT FK_Reset_Users FOREIGN KEY (UserId) REFERENCES Users(UserId),
    CONSTRAINT CK_Reset_Attempts CHECK (Attempts >= 0)
);
GO

-- 05. DANH MUC
CREATE TABLE Categories (
    CategoryId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Categories PRIMARY KEY,
    CategoryName NVARCHAR(100) NOT NULL,
    Description NVARCHAR(500) NULL,
    CONSTRAINT UQ_Categories_Name UNIQUE (CategoryName)
);
GO

-- 06. SACH / SO LUONG TON / ANH BIA
CREATE TABLE Books (
    BookId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Books PRIMARY KEY,
    CategoryId INT NOT NULL,
    Title NVARCHAR(200) NOT NULL,
    Author NVARCHAR(150) NOT NULL,
    Publisher NVARCHAR(150) NULL,
    PublicationYear INT NULL,
    ISBN VARCHAR(20) NULL,
    Description NVARCHAR(2000) NULL,
    CoverUrl NVARCHAR(500) NULL,
    RentalPricePerDay INT NOT NULL,
    DepositAmount INT NOT NULL CONSTRAINT DF_Books_Deposit DEFAULT(0),
    TotalQuantity INT NOT NULL CONSTRAINT DF_Books_TotalQty DEFAULT(0),
    AvailableQuantity INT NOT NULL CONSTRAINT DF_Books_AvailableQty DEFAULT(0),
    IsActive BIT NOT NULL CONSTRAINT DF_Books_IsActive DEFAULT(1),
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Books_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT FK_Books_Categories FOREIGN KEY (CategoryId) REFERENCES Categories(CategoryId),
    CONSTRAINT CK_Books_Price CHECK (RentalPricePerDay > 0 AND DepositAmount >= 0),
    CONSTRAINT CK_Books_Quantity CHECK (
        TotalQuantity >= 0 AND AvailableQuantity >= 0 AND AvailableQuantity <= TotalQuantity
    )
);
GO

-- 07. CAC HINH KHAC CUA SACH
CREATE TABLE BookImages (
    ImageId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_BookImages PRIMARY KEY,
    BookId INT NOT NULL,
    ImageUrl NVARCHAR(500) NOT NULL,
    DisplayOrder INT NOT NULL CONSTRAINT DF_BookImages_DisplayOrder DEFAULT(0),
    CONSTRAINT FK_BookImages_Books FOREIGN KEY (BookId) REFERENCES Books(BookId)
);
GO

-- 08. SACH YEU THICH
CREATE TABLE Favorites (
    CustomerId VARCHAR(8) NOT NULL,
    BookId INT NOT NULL,
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Favorites_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT PK_Favorites PRIMARY KEY (CustomerId,BookId),
    CONSTRAINT FK_Favorites_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_Favorites_Books FOREIGN KEY (BookId) REFERENCES Books(BookId)
);
GO

-- 09. LICH SU XEM: PHUC VU GOI Y SACH
CREATE TABLE BookViews (
    CustomerId VARCHAR(8) NOT NULL,
    BookId INT NOT NULL,
    ViewCount INT NOT NULL CONSTRAINT DF_BookViews_Count DEFAULT(1),
    LastViewedAt DATETIME2 NOT NULL CONSTRAINT DF_BookViews_Last DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT PK_BookViews PRIMARY KEY (CustomerId,BookId),
    CONSTRAINT FK_BookViews_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_BookViews_Books FOREIGN KEY (BookId) REFERENCES Books(BookId),
    CONSTRAINT CK_BookViews_Count CHECK (ViewCount >= 1)
);
GO

-- 10. GIO HANG
CREATE TABLE CartItems (
    CustomerId VARCHAR(8) NOT NULL,
    BookId INT NOT NULL,
    Quantity INT NOT NULL CONSTRAINT DF_Cart_Quantity DEFAULT(1),
    AddedAt DATETIME2 NOT NULL CONSTRAINT DF_Cart_AddedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT PK_CartItems PRIMARY KEY (CustomerId,BookId),
    CONSTRAINT FK_Cart_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_Cart_Books FOREIGN KEY (BookId) REFERENCES Books(BookId),
    CONSTRAINT CK_Cart_Quantity CHECK (Quantity BETWEEN 1 AND 10)
);
GO

-- 11. DANH GIA SACH
CREATE TABLE Reviews (
    ReviewId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Reviews PRIMARY KEY,
    CustomerId VARCHAR(8) NOT NULL,
    BookId INT NOT NULL,
    Rating INT NOT NULL,
    Comment NVARCHAR(1000) NULL,
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Reviews_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT FK_Reviews_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_Reviews_Books FOREIGN KEY (BookId) REFERENCES Books(BookId),
    CONSTRAINT CK_Reviews_Rating CHECK (Rating BETWEEN 1 AND 5),
    CONSTRAINT UQ_Reviews_Customer_Book UNIQUE (CustomerId,BookId)
);
GO

-- 12. MA GIAM GIA
CREATE TABLE DiscountCodes (
    DiscountId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_DiscountCodes PRIMARY KEY,
    Code VARCHAR(30) NOT NULL,
    DiscountType VARCHAR(10) NOT NULL,
    DiscountValue INT NOT NULL,
    StartDate DATETIME2 NOT NULL,
    EndDate DATETIME2 NOT NULL,
    UsageLimit INT NULL,
    UsedCount INT NOT NULL CONSTRAINT DF_DiscountCodes_UsedCount DEFAULT(0),
    IsActive BIT NOT NULL CONSTRAINT DF_DiscountCodes_IsActive DEFAULT(1),
    CONSTRAINT UQ_DiscountCodes_Code UNIQUE (Code),
    CONSTRAINT CK_DiscountCodes_Type CHECK (DiscountType IN ('PERCENT','AMOUNT')),
    CONSTRAINT CK_DiscountCodes_Value CHECK (
        DiscountValue > 0 AND (DiscountType='AMOUNT' OR DiscountValue<=100)
    ),
    CONSTRAINT CK_DiscountCodes_Dates CHECK (EndDate > StartDate),
    CONSTRAINT CK_DiscountCodes_Use CHECK (
        UsedCount >= 0 AND (UsageLimit IS NULL OR UsageLimit >= UsedCount)
    )
);
GO

-- 13. DON THUE
CREATE TABLE RentalOrders (
    OrderId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_RentalOrders PRIMARY KEY,
    CustomerId VARCHAR(8) NOT NULL,
    ApprovedBy VARCHAR(8) NULL,
    DiscountId INT NULL,
    RentalDays INT NOT NULL,
    RentalTotal INT NOT NULL CONSTRAINT DF_RentalOrders_RentalTotal DEFAULT(0),
    DepositTotal INT NOT NULL CONSTRAINT DF_RentalOrders_DepositTotal DEFAULT(0),
    DiscountAmount INT NOT NULL CONSTRAINT DF_RentalOrders_Discount DEFAULT(0),
    Status VARCHAR(20) NOT NULL CONSTRAINT DF_RentalOrders_Status DEFAULT('PENDING'),
    PaymentMethod VARCHAR(20) NOT NULL CONSTRAINT DF_RentalOrders_PayMethod DEFAULT('AT_COUNTER'),
    Note NVARCHAR(500) NULL,
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_RentalOrders_CreatedAt DEFAULT(SYSUTCDATETIME()),
    ApprovedAt DATETIME2 NULL,
    StartDate DATETIME2 NULL,
    DueDate DATETIME2 NULL,
    CompletedAt DATETIME2 NULL,
    CONSTRAINT FK_RentalOrders_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_RentalOrders_Employees FOREIGN KEY (ApprovedBy) REFERENCES EmployeeProfiles(UserId),
    CONSTRAINT FK_RentalOrders_Discounts FOREIGN KEY (DiscountId) REFERENCES DiscountCodes(DiscountId),
    CONSTRAINT CK_RentalOrders_Days CHECK (RentalDays BETWEEN 1 AND 30),
    CONSTRAINT CK_RentalOrders_Amounts CHECK (
        RentalTotal >= 0 AND DepositTotal >= 0 AND DiscountAmount >= 0 AND DiscountAmount <= RentalTotal
    ),
    CONSTRAINT CK_RentalOrders_Status CHECK (
        Status IN ('PENDING','APPROVED','REJECTED','ACTIVE','RETURNED','CANCELLED','OVERDUE')
    ),
    CONSTRAINT CK_RentalOrders_PaymentMethod CHECK (
        PaymentMethod IN ('AT_COUNTER','BANK_TRANSFER','ONLINE')
    )
);
GO

-- 14. CHI TIET DON THUE
CREATE TABLE RentalOrderItems (
    OrderItemId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_RentalOrderItems PRIMARY KEY,
    OrderId INT NOT NULL,
    BookId INT NOT NULL,
    Quantity INT NOT NULL,
    UnitDailyPrice INT NOT NULL,
    UnitDeposit INT NOT NULL,
    CONSTRAINT FK_RentalOrderItems_Orders FOREIGN KEY (OrderId) REFERENCES RentalOrders(OrderId),
    CONSTRAINT FK_RentalOrderItems_Books FOREIGN KEY (BookId) REFERENCES Books(BookId),
    CONSTRAINT CK_RentalOrderItems_Qty CHECK (Quantity BETWEEN 1 AND 10),
    CONSTRAINT CK_RentalOrderItems_Price CHECK (UnitDailyPrice > 0 AND UnitDeposit >= 0),
    CONSTRAINT UQ_RentalOrderItems_Order_Book UNIQUE (OrderId,BookId)
);
GO

-- 15. PHIEU TRA SACH (co the tra tung phan)
CREATE TABLE ReturnRecords (
    ReturnId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ReturnRecords PRIMARY KEY,
    OrderItemId INT NOT NULL,
    EmployeeId VARCHAR(8) NOT NULL,
    ReturnedQuantity INT NOT NULL,
    BookCondition VARCHAR(20) NOT NULL,
    LateFee INT NOT NULL CONSTRAINT DF_ReturnRecords_LateFee DEFAULT(0),
    DamageFee INT NOT NULL CONSTRAINT DF_ReturnRecords_DamageFee DEFAULT(0),
    ReturnedAt DATETIME2 NOT NULL CONSTRAINT DF_ReturnRecords_ReturnedAt DEFAULT(SYSUTCDATETIME()),
    Note NVARCHAR(500) NULL,
    CONSTRAINT FK_ReturnRecords_OrderItems FOREIGN KEY (OrderItemId) REFERENCES RentalOrderItems(OrderItemId),
    CONSTRAINT FK_ReturnRecords_Employees FOREIGN KEY (EmployeeId) REFERENCES EmployeeProfiles(UserId),
    CONSTRAINT CK_ReturnRecords_Quantity CHECK (ReturnedQuantity > 0),
    CONSTRAINT CK_ReturnRecords_Fees CHECK (LateFee >= 0 AND DamageFee >= 0),
    CONSTRAINT CK_ReturnRecords_Condition CHECK (BookCondition IN ('GOOD','DAMAGED','LOST'))
);
GO

-- 16. THANH TOAN / HOAN COC
CREATE TABLE Payments (
    PaymentId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Payments PRIMARY KEY,
    OrderId INT NOT NULL,
    ProcessedBy VARCHAR(8) NULL,
    PaymentType VARCHAR(20) NOT NULL,
    PaymentMethod VARCHAR(20) NOT NULL,
    Amount INT NOT NULL,
    Status VARCHAR(20) NOT NULL CONSTRAINT DF_Payments_Status DEFAULT('PENDING'),
    TransactionCode VARCHAR(100) NULL,
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Payments_CreatedAt DEFAULT(SYSUTCDATETIME()),
    PaidAt DATETIME2 NULL,
    CONSTRAINT FK_Payments_Orders FOREIGN KEY (OrderId) REFERENCES RentalOrders(OrderId),
    CONSTRAINT FK_Payments_Employees FOREIGN KEY (ProcessedBy) REFERENCES EmployeeProfiles(UserId),
    CONSTRAINT CK_Payments_Amount CHECK (Amount > 0),
    CONSTRAINT CK_Payments_Type CHECK (PaymentType IN ('RENT','DEPOSIT','FINE','DEPOSIT_REFUND')),
    CONSTRAINT CK_Payments_Method CHECK (PaymentMethod IN ('CASH','BANK_TRANSFER','ONLINE')),
    CONSTRAINT CK_Payments_Status CHECK (Status IN ('PENDING','PAID','FAILED','REFUNDED'))
);
GO

-- 17. THONG BAO
CREATE TABLE Notifications (
    NotificationId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Notifications PRIMARY KEY,
    UserId VARCHAR(8) NOT NULL,
    OrderId INT NULL,
    Title NVARCHAR(200) NOT NULL,
    Content NVARCHAR(1000) NOT NULL,
    IsRead BIT NOT NULL CONSTRAINT DF_Notifications_Read DEFAULT(0),
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_Notifications_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT FK_Notifications_Users FOREIGN KEY (UserId) REFERENCES Users(UserId),
    CONSTRAINT FK_Notifications_Orders FOREIGN KEY (OrderId) REFERENCES RentalOrders(OrderId)
);
GO

-- 18. PHIEU HO TRO
CREATE TABLE SupportTickets (
    TicketId INT IDENTITY(1,1) NOT NULL CONSTRAINT PK_SupportTickets PRIMARY KEY,
    CustomerId VARCHAR(8) NOT NULL,
    EmployeeId VARCHAR(8) NULL,
    Subject NVARCHAR(200) NOT NULL,
    Content NVARCHAR(2000) NOT NULL,
    Status VARCHAR(20) NOT NULL CONSTRAINT DF_SupportTickets_Status DEFAULT('OPEN'),
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_SupportTickets_CreatedAt DEFAULT(SYSUTCDATETIME()),
    ResolvedAt DATETIME2 NULL,
    CONSTRAINT FK_SupportTickets_Customers FOREIGN KEY (CustomerId) REFERENCES CustomerProfiles(UserId),
    CONSTRAINT FK_SupportTickets_Employees FOREIGN KEY (EmployeeId) REFERENCES EmployeeProfiles(UserId),
    CONSTRAINT CK_SupportTickets_Status CHECK (Status IN ('OPEN','IN_PROGRESS','RESOLVED','CLOSED'))
);
GO

-- 19. NHAT KY TAC VU
CREATE TABLE AuditLogs (
    LogId BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_AuditLogs PRIMARY KEY,
    UserId VARCHAR(8) NULL,
    ActionName VARCHAR(100) NOT NULL,
    EntityName VARCHAR(100) NOT NULL,
    EntityId INT NULL,
    Details NVARCHAR(MAX) NULL,
    CreatedAt DATETIME2 NOT NULL CONSTRAINT DF_AuditLogs_CreatedAt DEFAULT(SYSUTCDATETIME()),
    CONSTRAINT FK_AuditLogs_Users FOREIGN KEY (UserId) REFERENCES Users(UserId)
);
GO

-- INDEX HO TRO API
CREATE INDEX IX_Books_Category ON Books(CategoryId,IsActive);
GO
CREATE INDEX IX_RentalOrders_Customer ON RentalOrders(CustomerId,CreatedAt DESC);
GO
CREATE INDEX IX_RentalOrders_Status ON RentalOrders(Status,CreatedAt DESC);
GO
CREATE INDEX IX_Notifications_User ON Notifications(UserId,IsRead,CreatedAt DESC);
GO
CREATE INDEX IX_BookImages_Book ON BookImages(BookId,DisplayOrder);
GO
CREATE INDEX IX_RentalOrderItems_Book ON RentalOrderItems(BookId);
GO

-- 20. BO DEM TU DONG CAP MA TAI KHOAN
-- KH000001, KH000002... / NV000001, NV000002... / AD000001, AD000002...
-- SEQUENCE tao so doc lap cho tung loai tai khoan; co the bi khuyet so neu giao dich that bai.
CREATE SEQUENCE Seq_MaKH AS INT START WITH 1 INCREMENT BY 1 NO CYCLE;
GO
CREATE SEQUENCE Seq_MaNV AS INT START WITH 1 INCREMENT BY 1 NO CYCLE;
GO
CREATE SEQUENCE Seq_MaAD AS INT START WITH 1 INCREMENT BY 1 NO CYCLE;
GO

-- 21. THU TUC CAP MA + TAO TAI KHOAN CHUNG
-- Goi qua API; password phai duoc bam (bcrypt/scrypt/Argon2) o BACKEND truoc khi goi.
-- KHACH HANG khong duoc tu chon Role=EMPLOYEE hoac ADMIN.
-- Chi API quan tri co quyen tao NV/AD; khong cong khai thu tuc nay qua endpoint dang ky.
CREATE PROCEDURE TaoTaiKhoan
    @FullName NVARCHAR(100),
    @Email NVARCHAR(254),
    @PasswordHash NVARCHAR(255),
    @Role VARCHAR(20),
    @Phone VARCHAR(15) = NULL,
    @Address NVARCHAR(300) = NULL,
    @Position NVARCHAR(100) = NULL,
    @UserId VARCHAR(8) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    IF @Role IS NULL OR @Role NOT IN ('CUSTOMER','EMPLOYEE','ADMIN')
        THROW 51001, 'Role khong hop le', 1;

    IF NULLIF(LTRIM(RTRIM(@FullName)), N'') IS NULL
       OR NULLIF(LTRIM(RTRIM(@Email)), N'') IS NULL
       OR NULLIF(LTRIM(RTRIM(@PasswordHash)), N'') IS NULL
        THROW 51003, 'Thieu ten, email hoac ma bam mat khau', 1;

    DECLARE @So INT;
    DECLARE @TienTo VARCHAR(2);
    SET @UserId = NULL;

    BEGIN TRY
        BEGIN TRANSACTION;

        IF @Role = 'CUSTOMER'
        BEGIN
            SET @TienTo = 'KH';
            SET @So = NEXT VALUE FOR Seq_MaKH;
        END
        ELSE IF @Role = 'EMPLOYEE'
        BEGIN
            SET @TienTo = 'NV';
            SET @So = NEXT VALUE FOR Seq_MaNV;
        END
        ELSE
        BEGIN
            SET @TienTo = 'AD';
            SET @So = NEXT VALUE FOR Seq_MaAD;
        END;

        IF @So > 999999
            THROW 51002, 'Da dung het 6 chu so cho ma tai khoan', 1;

        SET @UserId = @TienTo + RIGHT('000000' + CONVERT(VARCHAR(12), @So), 6);

        INSERT INTO Users (UserId,FullName,Email,PasswordHash,Phone,Role)
        VALUES (@UserId,@FullName,@Email,@PasswordHash,@Phone,@Role);

        IF @Role = 'CUSTOMER'
        BEGIN
            INSERT INTO CustomerProfiles (UserId,Address)
            VALUES (@UserId,@Address);
        END
        ELSE IF @Role = 'EMPLOYEE'
        BEGIN
            INSERT INTO EmployeeProfiles (UserId,EmployeeCode,Position)
            VALUES (@UserId,@UserId,COALESCE(NULLIF(@Position,N''),N'Nhân viên'));
        END;

        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        SET @UserId = NULL;
        THROW;
    END CATCH
END;
GO

-- 22. THU TUC DANG KY CHI DANH CHO KHACH HANG
-- API dang ky cong khai NEN goi thu tuc nay de khong nhan Role tu nguoi dung.
CREATE PROCEDURE DangKyKhachHang
    @FullName NVARCHAR(100),
    @Email NVARCHAR(254),
    @PasswordHash NVARCHAR(255),
    @Phone VARCHAR(15) = NULL,
    @Address NVARCHAR(300) = NULL,
    @UserId VARCHAR(8) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    EXEC TaoTaiKhoan
        @FullName = @FullName,
        @Email = @Email,
        @PasswordHash = @PasswordHash,
        @Role = 'CUSTOMER',
        @Phone = @Phone,
        @Address = @Address,
        @UserId = @UserId OUTPUT;
END;
GO
