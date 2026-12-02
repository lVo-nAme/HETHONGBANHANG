# He Thong Quan Ly Cua Hang Giay Dep (Java Console + Maven + SQL Server)

## Cau truc du an

- `database/ShoeStoreDB.sql`: Script tao co so du lieu va du lieu mau.
- `src/config/`: Cau hinh ket noi JDBC toi SQL Server.
- `src/model/`: Cac thuc the (`User`, `Role`, `Product`, `Order`, `OrderItem`).
- `src/dao/`: Tang truy xuat du lieu SQL Server (`UserDAO`, `ProductDAO`, `OrderDAO`).
- `src/service/`: Tang xu ly nghiep vu (`AuthService`, `ProductService`, `OrderService`).
- `src/ui/`: Giao dien Console phan quyen (`AuthMenu`, `UserMenu`, `StaffMenu`, `AdminMenu`) va kiem tra dau vao (`ConsoleHelper`).
- `src/Main.java`: Diem khoi chay chuong trinh.

## Huong dan cai dat & chay tren may moi

1. **Khoi tao Database (SSMS):**
   - Mo file `database/ShoeStoreDB.sql` trong SQL Server Management Studio (SSMS) va nhan `F5`.
   - Mo **SQL Server Configuration Manager** -> **SQL Server Network Configuration** -> bat **TCP/IP** va gan cong **TCP Port = 1433** trong muc `IPAll`.
   - Vao **SQL Server Services** -> **Restart** dich vu SQL Server.
2. **Cau hinh ket noi (neu can):**
   - Kiem tra `src/config/DatabaseConnection.java` (mac dinh: `localhost:1433`, DB `ShoeStoreDB`, user `sa`, pass `123456`).
3. **Chay ung dung (VS Code):**
   - Mo thu muc du an bang VS Code, nhan `Shift + Alt + U` de Maven tai driver `mssql-jdbc`.
   - Mo `src/Main.java` va bam **Run** (`F5`).

## Tai khoan mau

- **Admin:** `admin` / `123456`
- **Staff:** `staff1` / `123456`
- **Customer:** `khach1` / `123456`
