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

    // Tong chieu rong moi dong = 98 ky tu
    System.out.println("\n");
    sb.append("+=========================================================================================================+\n");
    sb.append("|                                              HOA DON BAN HANG                                           |\n");
    sb.append("+=========================================================================================================+\n");

    // 2 + 12 + 3 + 27 + 3 + 12 + 3 + 31 + 3 = 96 ky tu noi dung + 2 dau '|' = 98
    sb.append(String.format("|  %-12s: %-27s |  %-12s: %-31s             |\n",
            "Ma don", orderId, "Ngay lap", orderDate.format(fmt)));
    sb.append(String.format("|  %-12s: %-27s |  %-12s: %-31s             |\n",
            "Khach hang", customerName + " (" + customerUsername + ")", "Trang thai", status));

    sb.append("+---------------------------------------------------------------------------------------------------------+\n");
    sb.append("|  CHI TIET SAN PHAM:                                                                                     |\n");
    sb.append("|  ~~~~~~~~~~~~~~~~~~                                                                                     |\n");
    // item.toString() co do dai chuan 92 ky tu -> 2 + 92 + 4 = 98 ky tu
    for (OrderItem item : items) {
        sb.append(String.format("|  %-92s  |\n", item.toString()));
    }

    sb.append("+---------------------------------------------------------------------------------------------------------+\n");
    // 2 + 27 + 65 + 4 = 98 ky tu
    sb.append(String.format("|  %-27s     %,65.0f VND  |\n", ">>> TONG CONG THANH TOAN :", totalAmount));
    sb.append("+=========================================================================================================+\n");

    return sb.toString();
    }
}