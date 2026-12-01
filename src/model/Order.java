package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private int customerId;
    private String customerUsername;
    private String customerName;
    private LocalDate orderDate;
    private String status; // CHO_DUYET, DA_DUYET, DA_HUY
    private double totalAmount;
    private List<OrderItem> items;

    public Order(String orderId, int customerId, String customerUsername, String customerName,
                 LocalDate orderDate, String status, double totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerUsername = customerUsername;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = new ArrayList<>();
    }

    public String getOrderId() { return orderId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getCustomerName() { return customerName; }
    public LocalDate getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String formatInvoice() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("================================================================================\n");
        sb.append(String.format("MA DON: %-10s | NGAY: %-12s | TRANG THAI: %s\n",
                orderId, orderDate.format(fmt), status));
        sb.append(String.format("KHACH HANG: %s (%s)\n", customerName, customerUsername));
        sb.append("CHI TIET SAN PHAM:\n");
        for (OrderItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        sb.append(String.format("TONG CONG: %,15.0f VND\n", totalAmount));
        sb.append("================================================================================");
        return sb.toString();
    }
}