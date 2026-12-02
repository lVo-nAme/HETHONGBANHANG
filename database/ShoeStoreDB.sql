-- ============================================================================
-- SCRIPT KHOI TAO CO SO DU LIEU HE THONG QUAN LY CUA HANG GIAY DEP (ShoeStoreDB)
-- Huong dan: Mo file nay trong SSMS va nhan F5 (Execute)
-- ============================================================================

IF DB_ID('ShoeStoreDB') IS NULL
BEGIN
    CREATE DATABASE ShoeStoreDB;
END
GO

USE ShoeStoreDB;
GO

-- 1. Bang Users (Tai khoan nguoi dung & phan quyen)
IF OBJECT_ID('dbo.Users', 'U') IS NULL
BEGIN
    CREATE TABLE Users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE,
        password VARCHAR(100) NOT NULL,
        full_name VARCHAR(100) NOT NULL,
        role VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'STAFF', 'ADMIN')),
        is_active BIT NOT NULL DEFAULT 1
    );
END
GO

-- 2. Bang Products (Danh muc giay dep & ton kho)
IF OBJECT_ID('dbo.Products', 'U') IS NULL
BEGIN
    CREATE TABLE Products (
        id VARCHAR(20) PRIMARY KEY,
        name VARCHAR(120) NOT NULL,
        brand VARCHAR(60) NOT NULL,
        size INT NOT NULL,
        price DECIMAL(15, 2) NOT NULL CHECK (price > 0),
        stock_quantity INT NOT NULL CHECK (stock_quantity >= 0)
    );
END
GO

-- 3. Bang Orders (Don dat hang)
IF OBJECT_ID('dbo.Orders', 'U') IS NULL
BEGIN
    CREATE TABLE Orders (
        order_id VARCHAR(20) PRIMARY KEY,
        customer_id INT NOT NULL FOREIGN KEY REFERENCES Users(id),
        order_date DATE NOT NULL,
        status VARCHAR(20) NOT NULL CHECK (status IN ('CHO_DUYET', 'DA_DUYET', 'DA_HUY')),
        total_amount DECIMAL(15, 2) NOT NULL CHECK (total_amount >= 0)
    );
END
GO

-- 4. Bang OrderItems (Chi tiet tung san pham trong don hang)
IF OBJECT_ID('dbo.OrderItems', 'U') IS NULL
BEGIN
    CREATE TABLE OrderItems (
        id INT IDENTITY(1,1) PRIMARY KEY,
        order_id VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Orders(order_id) ON DELETE CASCADE,
        product_id VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Products(id),
        buy_quantity INT NOT NULL CHECK (buy_quantity > 0),
        unit_price DECIMAL(15, 2) NOT NULL CHECK (unit_price > 0)
    );
END
GO

-- ============================================================================
-- CHEN DU LIEU MAU BAN DAU (CHI CHEN NEU CHUA CO)
-- ============================================================================

IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'admin')
BEGIN
    INSERT INTO Users (username, password, full_name, role, is_active) VALUES
    ('admin', '123456', 'Quan Tri Vien', 'ADMIN', 1),
    ('staff1', '123456', 'Nhan Vien Ban Hang', 'STAFF', 1),
    ('khach1', '123456', 'Nguyen Van A', 'CUSTOMER', 1);
END
GO

IF NOT EXISTS (SELECT 1 FROM Products WHERE id = 'G01')
BEGIN
    INSERT INTO Products (id, name, brand, size, price, stock_quantity) VALUES
    ('G01', 'Nike Air Force 1', 'Nike', 41, 2500000, 15),
    ('G02', 'Adidas Ultraboost', 'Adidas', 42, 3200000, 10),
    ('G03', 'Bitis Hunter X', 'Bitis', 40, 950000, 25),
    ('G04', 'Dep Crocs Classic', 'Crocs', 39, 1100000, 20),
    ('G05', 'Converse Chuck 70', 'Converse', 41, 1650000, 12);
END
GO

-- ============================================================================
-- BAT CHE DO MIXED MODE & KICH HOAT TAI KHOAN 'sa' (MAT KHAU: 123456)
-- Luu y: Sau khi chay xong can Restart SQL Server Service de ap dung
-- ============================================================================
USE [master];
GO
EXEC xp_instance_regwrite N'HKEY_LOCAL_MACHINE', N'Software\Microsoft\Microsoft SQL Server\MSSQLServer', N'LoginMode', REG_DWORD, 2;
GO
ALTER LOGIN [sa] WITH PASSWORD=N'123456', CHECK_EXPIRATION=OFF, CHECK_POLICY=OFF;
GO
ALTER LOGIN [sa] ENABLE;
GO