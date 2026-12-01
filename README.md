# Shoe Store Management (Java + JDBC + SQL Server)

## 1. Chuẩn bị

- Cài đặt **SQL Server** và chạy lần lượt `sql/01_create_tables.sql` rồi `sql/02_seed_data.sql`.
- Tải 2 file `.jar` đặt vào thư mục `lib/`:
  - `mssql-jdbc-12.x.x.jre17.jar` (hoặc bản phù hợp JDK của bạn)
  - `jbcrypt-0.4.jar`
- Cập nhật `HOST`, `PORT`, `USER`, `PASSWORD` trong `src/config/DatabaseConnection.java`.

## 2. Biên dịch và chạy qua Terminal (tại thư mục gốc dự án)

- **Windows (PowerShell / CMD):**
  ```powershell
  javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName })
  java -cp "bin;lib/*" Main
  ```
