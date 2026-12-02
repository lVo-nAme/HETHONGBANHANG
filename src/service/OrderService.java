package service;

import dao.OrderDAO;
import dao.ProductDAO;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Order;
import model.OrderItem;
import model.Product;
import model.User;

public class OrderService {
    private OrderDAO orderDAO;
    private ProductDAO productDAO;

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.productDAO = new ProductDAO();
    }

    public Order createOrder(User customer, List<OrderItem> items) throws SQLException {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubTotal();
        }
        String orderId = orderDAO.generateNextOrderId();
        Order order = new Order(orderId, customer.getId(), customer.getUsername(),
                customer.getFullName(), LocalDate.now(), "CHO_DUYET", total);
        order.setItems(items);
        orderDAO.createOrderWithItems(order);
        return order;
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.findAll();
    }

    public List<Order> getOrdersByCustomer(int customerId) throws SQLException {
        return orderDAO.findByCustomerId(customerId);
    }

    public List<Order> getOrdersByDateRange(LocalDate fromDate, LocalDate toDate) throws SQLException {
        return orderDAO.findByDateRange(fromDate, toDate);
    }

    public String approveOrder(String orderId) throws SQLException {
        Order order = orderDAO.findById(orderId);
        if (order == null) return "Khong tim thay don hang!";
        if ("DA_DUYET".equals(order.getStatus())) return "Don hang da duoc duyet truoc do!";
        if ("DA_HUY".equals(order.getStatus())) return "Don hang da huy, khong the duyet!";

        for (OrderItem item : order.getItems()) {
            Product p = productDAO.findById(item.getProductId());
            if (p == null || p.getStockQuantity() < item.getBuyQuantity()) {
                int avail = (p == null) ? 0 : p.getStockQuantity();
                return "Khong du ton kho cho san pham " + item.getProductName() + " (Con: " + avail + ")";
            }
        }

        orderDAO.updateStatusWithStock(orderId, "DA_DUYET", -1, productDAO);
        return "Duyet don " + orderId + " thanh cong! Da tru ton kho.";
    }

    public String cancelOrder(String orderId) throws SQLException {
        Order order = orderDAO.findById(orderId);
        if (order == null) return "Khong tim thay don hang!";
        if ("DA_HUY".equals(order.getStatus())) return "Don hang da bi huy truoc do!";

        int stockDir = "DA_DUYET".equals(order.getStatus()) ? 1 : 0;
        orderDAO.updateStatusWithStock(orderId, "DA_HUY", stockDir, productDAO);

        if (stockDir == 1) {
            return "Huy don " + orderId + " thanh cong! Da hoan tra so luong san pham ve kho.";
        }
        return "Huy don " + orderId + " thanh cong!";
    }

    public String printAndSaveInvoice(String orderId) throws SQLException {
        Order order = orderDAO.findById(orderId);
        if (order == null) return "Khong tim thay don hang!";

        String content = order.formatInvoice();
        System.out.println("\n>>> IN HOA DON BAN HANG <<<");
        System.out.println(content);

        String fileName = "HoaDon_" + order.getOrderId() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println(content);
            return "Da luu hoa don thanh cong vao file: " + fileName;
        } catch (IOException e) {
            return "Loi khi ghi file hoa don: " + e.getMessage();
        }
    }

    public void printSalesStatistics() throws SQLException {
        List<Order> all = orderDAO.findAll();
        int approved = 0, pending = 0, canceled = 0, totalShoesSold = 0;
        double revenue = 0;

        for (Order o : all) {
            switch (o.getStatus()) {
                case "DA_DUYET":
                    approved++;
                    revenue += o.getTotalAmount();
                    for (OrderItem item : o.getItems()) {
                        totalShoesSold += item.getBuyQuantity();
                    }
                    break;
                case "CHO_DUYET":
                    pending++;
                    break;
                case "DA_HUY":
                    canceled++;
                    break;
            }
        }

        System.out.println("\n================ BAO CAO THONG KE BAN HANG ================");
        System.out.println("Tong so don hang      : " + all.size());
        System.out.println(" - Don DA DUYET       : " + approved);
        System.out.println(" - Don CHO DUYET      : " + pending);
        System.out.println(" - Don DA HUY         : " + canceled);
        System.out.println("Tong doi giay da ban  : " + totalShoesSold + " doi");
        System.out.printf("TONG DOANH THU        : %,.0f VND\n", revenue);
        System.out.println("============================================================");
    }
}