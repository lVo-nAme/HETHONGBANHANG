package dao;

import config.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderItem;

public class OrderDAO {

    public String generateNextOrderId() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM Orders";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int count = rs.next() ? rs.getInt("cnt") : 0;
            int next = count + 1;
            while (true) {
                String candidate = String.format("HD%03d", next++);
                if (findById(candidate) == null) return candidate;
            }
        }
    }

    public void createOrderWithItems(Order order) throws SQLException {
        String insertOrder = "INSERT INTO Orders (order_id, customer_id, order_date, status, total_amount) VALUES (?, ?, ?, ?, ?)";
        String insertItem = "INSERT INTO OrderItems (order_id, product_id, buy_quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psO = conn.prepareStatement(insertOrder)) {
                    psO.setString(1, order.getOrderId());
                    psO.setInt(2, order.getCustomerId());
                    psO.setDate(3, Date.valueOf(order.getOrderDate()));
                    psO.setString(4, order.getStatus());
                    psO.setDouble(5, order.getTotalAmount());
                    psO.executeUpdate();
                }

                try (PreparedStatement psI = conn.prepareStatement(insertItem)) {
                    for (OrderItem item : order.getItems()) {
                        psI.setString(1, order.getOrderId());
                        psI.setString(2, item.getProductId());
                        psI.setInt(3, item.getBuyQuantity());
                        psI.setDouble(4, item.getUnitPrice());
                        psI.addBatch();
                    }
                    psI.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Order findById(String orderId) throws SQLException {
        String sql = "SELECT o.order_id, o.customer_id, u.username, u.full_name, o.order_date, o.status, o.total_amount " +
                     "FROM Orders o JOIN Users u ON o.customer_id = u.id WHERE o.order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrderRow(rs);
                    order.setItems(findItemsByOrderId(conn, order.getOrderId()));
                    return order;
                }
            }
        }
        return null;
    }

    public List<Order> findAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, u.username, u.full_name, o.order_date, o.status, o.total_amount " +
                     "FROM Orders o JOIN Users u ON o.customer_id = u.id ORDER BY o.order_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Order o = mapOrderRow(rs);
                o.setItems(findItemsByOrderId(conn, o.getOrderId()));
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> findByCustomerId(int customerId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, u.username, u.full_name, o.order_date, o.status, o.total_amount " +
                     "FROM Orders o JOIN Users u ON o.customer_id = u.id WHERE o.customer_id = ? ORDER BY o.order_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getOrderId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<Order> findByDateRange(LocalDate fromDate, LocalDate toDate) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, u.username, u.full_name, o.order_date, o.status, o.total_amount " +
                     "FROM Orders o JOIN Users u ON o.customer_id = u.id " +
                     "WHERE o.order_date BETWEEN ? AND ? ORDER BY o.order_date, o.order_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getOrderId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public void updateStatusWithStock(String orderId, String newStatus, int stockDirection, ProductDAO productDAO) throws SQLException {
        String updateSql = "UPDATE Orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (stockDirection != 0) {
                    List<OrderItem> items = findItemsByOrderId(conn, orderId);
                    for (OrderItem item : items) {
                        productDAO.adjustStock(conn, item.getProductId(), stockDirection * item.getBuyQuantity());
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus);
                    ps.setString(2, orderId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private List<OrderItem> findItemsByOrderId(Connection conn, String orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.product_id, p.name, p.size, oi.buy_quantity, oi.unit_price " +
                     "FROM OrderItems oi JOIN Products p ON oi.product_id = p.id WHERE oi.order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getString("product_id"),
                            rs.getString("name"),
                            rs.getInt("size"),
                            rs.getInt("buy_quantity"),
                            rs.getDouble("unit_price")
                    ));
                }
            }
        }
        return items;
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getString("order_id"),
                rs.getInt("customer_id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getDate("order_date").toLocalDate(),
                rs.getString("status"),
                rs.getDouble("total_amount")
        );
    }
}