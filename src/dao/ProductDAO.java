package dao;

import config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductDAO {

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, brand, size, price, stock_quantity FROM Products ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Product findById(String id) throws SQLException {
        String sql = "SELECT id, name, brand, size, price, stock_quantity FROM Products WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Product> search(String keyword) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, brand, size, price, stock_quantity FROM Products " +
                     "WHERE id LIKE ? OR name LIKE ? OR brand LIKE ? ORDER BY id";
        String pat = "%" + keyword + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pat);
            ps.setString(2, pat);
            ps.setString(3, pat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Product> filter(String nameKeyword, double minPrice, double maxPrice) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, brand, size, price, stock_quantity FROM Products " +
                     "WHERE name LIKE ? AND price BETWEEN ? AND ? ORDER BY price";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nameKeyword + "%");
            ps.setDouble(2, minPrice);
            ps.setDouble(3, maxPrice);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean insert(Product p) throws SQLException {
        String sql = "INSERT INTO Products (id, name, brand, size, price, stock_quantity) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getBrand());
            ps.setInt(4, p.getSize());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getStockQuantity());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE Products SET name = ?, brand = ?, size = ?, price = ?, stock_quantity = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getBrand());
            ps.setInt(3, p.getSize());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStockQuantity());
            ps.setString(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws SQLException {
        String sql = "DELETE FROM Products WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void adjustStock(Connection conn, String productId, int delta) throws SQLException {
        String sql = "UPDATE Products SET stock_quantity = stock_quantity + ? WHERE id = ? AND stock_quantity + ? >= 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, productId);
            ps.setInt(3, delta);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Khong du ton kho hoac khong tim thay san pham: " + productId);
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("brand"),
                rs.getInt("size"),
                rs.getDouble("price"),
                rs.getInt("stock_quantity")
        );
    }
}