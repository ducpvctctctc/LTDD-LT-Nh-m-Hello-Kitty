/* Nâng cấp CSDL hiện có, không xóa dữ liệu và không tạo tài khoản khách vãng lai.
   Chạy bằng tài khoản quản trị SQL Server. Có thể chạy lại sau khi thành công.
   Đơn cũ được đánh dấu LEGACY vì không có thông tin nguồn/tác giả đáng tin cậy.
*/
USE [ThuVienLaSach];
GO
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;
    IF COL_LENGTH('RentalOrders', 'OrderSource') IS NULL
    BEGIN
        ALTER TABLE RentalOrders ADD OrderSource VARCHAR(10) NOT NULL
            CONSTRAINT DF_RentalOrders_Source_Legacy DEFAULT('LEGACY') WITH VALUES;
        ALTER TABLE RentalOrders DROP CONSTRAINT DF_RentalOrders_Source_Legacy;
        EXEC(N'ALTER TABLE RentalOrders ADD CONSTRAINT DF_RentalOrders_Source DEFAULT(''ONLINE'') FOR OrderSource');
    END;
    IF COL_LENGTH('RentalOrders', 'CreatedBy') IS NULL
        ALTER TABLE RentalOrders ADD CreatedBy VARCHAR(8) NULL;
    IF COL_LENGTH('RentalOrders', 'GuestName') IS NULL
        ALTER TABLE RentalOrders ADD GuestName NVARCHAR(100) NULL;
    IF COL_LENGTH('RentalOrders', 'GuestPhone') IS NULL
        ALTER TABLE RentalOrders ADD GuestPhone VARCHAR(15) NULL;
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('RentalOrders') AND name='CustomerId' AND is_nullable=0)
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('RentalOrders') AND name='IX_RentalOrders_Customer')
            DROP INDEX IX_RentalOrders_Customer ON RentalOrders;
        ALTER TABLE RentalOrders DROP CONSTRAINT FK_RentalOrders_Customers;
        ALTER TABLE RentalOrders ALTER COLUMN CustomerId VARCHAR(8) NULL;
        ALTER TABLE RentalOrders WITH CHECK ADD CONSTRAINT FK_RentalOrders_Customers FOREIGN KEY(CustomerId) REFERENCES CustomerProfiles(UserId);
        CREATE INDEX IX_RentalOrders_Customer ON RentalOrders(CustomerId,CreatedAt DESC);
    END;
    -- Dynamic DDL avoids compilation against columns not yet added in this batch.
    IF OBJECT_ID('FK_RentalOrders_CreatedBy','F') IS NULL
        EXEC(N'ALTER TABLE RentalOrders WITH CHECK ADD CONSTRAINT FK_RentalOrders_CreatedBy FOREIGN KEY(CreatedBy) REFERENCES EmployeeProfiles(UserId)');
    IF OBJECT_ID('CK_RentalOrders_Source_Renter','C') IS NULL
        EXEC(N'ALTER TABLE RentalOrders WITH CHECK ADD CONSTRAINT CK_RentalOrders_Source_Renter CHECK (
            (OrderSource IN (''ONLINE'',''LEGACY'') AND CustomerId IS NOT NULL AND CreatedBy IS NULL AND GuestName IS NULL AND GuestPhone IS NULL)
            OR (OrderSource=''COUNTER'' AND CreatedBy IS NOT NULL AND (
                (CustomerId IS NOT NULL AND GuestName IS NULL AND GuestPhone IS NULL)
                OR (CustomerId IS NULL AND GuestName IS NOT NULL AND LEN(LTRIM(RTRIM(GuestName)))>0 AND GuestPhone IS NOT NULL AND LEN(LTRIM(RTRIM(GuestPhone)))>0)
            )))');
    IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('RentalOrders') AND name='IX_RentalOrders_Creator')
        EXEC(N'CREATE INDEX IX_RentalOrders_Creator ON RentalOrders(OrderSource,CreatedBy,CreatedAt DESC)');
    COMMIT;
    PRINT N'Đã nâng cấp thuê tại quầy thành công.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK;
    THROW;
END CATCH;
GO
