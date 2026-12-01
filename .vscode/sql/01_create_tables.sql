IF DB_ID('ShoeStoreDB') IS NULL
    CREATE DATABASE ShoeStoreDB;
GO

USE ShoeStoreDB;
GO

CREATE TABLE Users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'STAFF', 'ADMIN')),
    is_active BIT NOT NULL DEFAULT 1
);

CREATE TABLE Products (
    id VARCHAR(20) PRIMARY KEY,
    name NVARCHAR(120) NOT NULL,
    brand NVARCHAR(60) NOT NULL,
    size INT NOT NULL,
    price DECIMAL(15, 2) NOT NULL,
    stock_quantity INT NOT NULL CHECK (stock_quantity >= 0)
);

CREATE TABLE Orders (
    order_id VARCHAR(20) PRIMARY KEY,
    customer_id INT NOT NULL FOREIGN KEY REFERENCES Users(id),
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('CHO_DUYET', 'DA_DUYET', 'DA_HUY')),
    total_amount DECIMAL(15, 2) NOT NULL
);

CREATE TABLE OrderItems (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Orders(order_id) ON DELETE CASCADE,
    product_id VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES Products(id),
    buy_quantity INT NOT NULL CHECK (buy_quantity > 0),
    unit_price DECIMAL(15, 2) NOT NULL
);