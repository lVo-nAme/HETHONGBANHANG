package service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderItem;
import model.Product;
import model.User;

public class OrderService {
    private List<Order> orders;
    private ProductService productService;
    private int orderCounter = 1;

    public OrderService(ProductService productService) {
        this.orders = new ArrayList<>();
        this.productService = productService;
    }

    public Order createOrder(User customer, List<OrderItem> items) {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubTotal();
        }
        String orderId = String.format("HD%03d", orderCounter++);
        Order order = new Order(orderId, customer.getId(), customer.getUsername(),
                customer.getFullName(), LocalDate.now(), "CHO_DUYET", total);
        order.setItems(items);
        orders.add(order);
        return order;
    }

    public List<Order> getAllOrders() {
        return orders;
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCustomerId() == customerId) {
                result.add(o);
            }
        }
        return result;
    }

    public List<Order> getOrdersByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (!o.getOrderDate().isBefore(fromDate) && !o.getOrderDate().isAfter(toDate)) {
                result.add(o);
            }
        }
        return result;
    }

    public Order findById(String orderId) {
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId)) {
                return o;
            }
        }
        return null;
    }

    // Khi duyet don hang: so san pham trong kho GIAM DI
    public String approveOrder(String orderId) {
        Order order = findById(orderId);
        if (order == null) return "Khong tim thay don hang!";
        if ("DA_DUYET".equals(order.getStatus())) return "Don hang da duoc duyet truoc do!";
        if ("DA_HUY".equals(order.getStatus())) return "Don hang da huy, khong the duyet!";

        for (OrderItem item : order.getItems()) {
            Product p = productService.getProductById(item.getProductId());
            if (p == null || p.getStockQuantity() < item.getBuyQuantity()) {
                int avail = (p == null) ? 0 : p.getStockQuantity();
                return "Khong du ton kho cho san pham " + item.getProductName() + " (Con: " + avail + ")";
            }
        }

        for (OrderItem item : order.getItems()) {
            Product p = productService.getProductById(item.getProductId());
            p.setStockQuantity(p.getStockQuantity() - item.getBuyQuantity());
        }
        order.setStatus("DA_DUYET");
        return "Duyet don " + orderId + " thanh cong! Da tru ton kho.";
    }

    // Khi huy don hang: neu don da duyet, so san pham se duoc TRA LAI kho
    public String cancelOrder(String orderId) {
        Order order = findById(orderId);
        if (order == null) return "Khong tim thay don hang!";
        if ("DA_HUY".equals(order.getStatus())) return "Don hang da bi huy truoc do!";

        if ("DA_DUYET".equals(order.getStatus())) {
            for (OrderItem item : order.getItems()) {
                Product p = productService.getProductById(item.getProductId());
                if (p != null) {
                    p.setStockQuantity(p.getStockQuantity() + item.getBuyQuantity());
                }
            }
            order.setStatus("DA_HUY");
            return "Huy don " + orderId + " thanh cong! Da hoan tra so luong san pham ve kho.";
        }

        order.setStatus("DA_HUY");
        return "Huy don " + orderId + " thanh cong!";
    }

    public String printAndSaveInvoice(String orderId) {
        Order order = findById(orderId);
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

    public void printSalesStatistics() {
        int approved = 0, pending = 0, canceled = 0, totalShoesSold = 0;
        double revenue = 0;

        for (Order o : orders) {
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
        System.out.println("Tong so don hang      : " + orders.size());
        System.out.println(" - Don DA DUYET       : " + approved);
        System.out.println(" - Don CHO DUYET      : " + pending);
        System.out.println(" - Don DA HUY         : " + canceled);
        System.out.println("Tong doi giay da ban  : " + totalShoesSold + " doi");
        System.out.printf("TONG DOANH THU        : %,.0f VND\n", revenue);
        System.out.println("============================================================");
    }
}