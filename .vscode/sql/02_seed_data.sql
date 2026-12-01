USE ShoeStoreDB;
GO

-- Password cho ca 3 tai khoan mau: 123456
INSERT INTO Users (username, password_hash, full_name, role, is_active) VALUES
('admin', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5a8i7k/5q5L8x6p6x5Z5x5Z5x5Z5e', N'Quản Trị Viên', 'ADMIN', 1),
('staff1', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5a8i7k/5q5L8x6p6x5Z5x5Z5x5Z5e', N'Nhân Viên Bán Hàng', 'STAFF', 1),
('khach1', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5a8i7k/5q5L8x6p6x5Z5x5Z5x5Z5e', N'Nguyễn Văn A', 'CUSTOMER', 1);

INSERT INTO Products (id, name, brand, size, price, stock_quantity) VALUES
('G01', N'Nike Air Force 1', N'Nike', 41, 2500000, 15),
('G02', N'Adidas Ultraboost', N'Adidas', 42, 3200000, 10),
('G03', N'Biti''s Hunter X', N'Biti''s', 40, 950000, 25),
('G04', N'Dép Crocs Classic', N'Crocs', 39, 1100000, 20),
('G05', N'Converse Chuck 70', N'Converse', 41, 1650000, 12);

INSERT INTO Orders (order_id, customer_id, order_date, status, total_amount) VALUES
('HD001', 3, '2026-12-01', 'DA_DUYET', 3450000);

INSERT INTO OrderItems (order_id, product_id, buy_quantity, unit_price) VALUES
('HD001', 'G01', 1, 2500000),
('HD001', 'G03', 1, 950000);