package ui;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Order;
import model.Product;
import model.User;
import service.OrderService;
import service.ProductService;

public class StaffMenu {
    protected ProductService productService;
    protected OrderService orderService;

    public StaffMenu(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    public void show(User staff) {
        while (true) {
            System.out.println("+===================================================================+");
            System.out.printf("|%-67s|%n", "                 MENU QUAN TRI VIEN / ADMIN SYSTEM                 ");
            System.out.println("+===================================================================+");
            System.out.printf("|  [%2d] %-60s|%n", 1, "Xem danh sach san pham & ton kho");
            System.out.printf("|  [%2d] %-60s|%n", 2, "Them san pham moi");
            System.out.printf("|  [%2d] %-60s|%n", 3, "Sua thong tin san pham");
            System.out.printf("|  [%2d] %-60s|%n", 4, "Xoa san pham");
            System.out.println("|  ---------------------------------------------------------------  |");
            System.out.printf("|  [%2d] %-60s|%n", 5, "Xem tat ca don hang");
            System.out.printf("|  [%2d] %-60s|%n", 6, "Duyet don hang (Giam ton kho)");
            System.out.printf("|  [%2d] %-60s|%n", 7, "Huy don hang (Hoan tra ton kho neu da duyet)");
            System.out.printf("|  [%2d] %-60s|%n", 8, "In hoa don ban hang & luu tru file (.txt)");
            System.out.printf("|  [%2d] %-60s|%n", 9, "Xem hoa don trong thoi diem tuy chon");
            System.out.println("|  ---------------------------------------------------------------  |");
            System.out.printf("|  [%2d] %-60s|%n", 10, "Xem thong ke, bao cao ban hang");
            System.out.printf("|  [%2d] %-60s|%n", 0, "Dang xuat");
            System.out.println("+===================================================================+");

            String choice = ConsoleHelper.readNonEmptyString("Chon chuc nang: ");
            try {
                switch (choice) {
                    case "1":
                        System.out.println("+--------------------------------------------------------------------------------------------+");
                        System.out.println("|                                    DANH SACH GIAY DEP                                      |");
                        System.out.println("+--------------------------------------------------------------------------------------------+");
                        List<Product> list = productService.getAllProducts();
                        if (list.isEmpty()) System.out.println("Danh sach san pham trong.");
                        else list.forEach(System.out::println);
                        System.out.println("+--------------------------------------------------------------------------------------------+");
                        break;
                    case "2":
                        handleAddProduct();
                        break;
                    case "3":
                        handleUpdateProduct();
                        break;
                    case "4":
                        String delId = ConsoleHelper.readCode("Nhap ma san pham can xoa: ");
                        System.out.println(productService.deleteProduct(delId) ? "Da xoa san pham!" : "Khong tim thay ma san pham!");
                        break;
                    case "5":
                        List<Order> all = orderService.getAllOrders();
                        if (all.isEmpty()) System.out.println("Chua co don hang nao.");
                        else all.forEach(o -> System.out.println(o.formatInvoice()));
                        break;
                    case "6":
                        String appId = ConsoleHelper.readCode("Nhap ma don can duyet: ");
                        System.out.println(orderService.approveOrder(appId));
                        break;
                    case "7":
                        String canId = ConsoleHelper.readCode("Nhap ma don can huy: ");
                        System.out.println(orderService.cancelOrder(canId));
                        break;
                    case "8":
                        String invId = ConsoleHelper.readCode("Nhap ma don can in & luu: ");
                        System.out.println(orderService.printAndSaveInvoice(invId));
                        break;
                    case "9":
                        handleViewByDateRange();
                        break;
                    case "10":
                        orderService.printSalesStatistics();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Lua chon khong hop le!");
                }
            } catch (SQLException e) {
                System.out.println("Loi CSDL: " + e.getMessage());
            }
        }
    }

    private void handleViewByDateRange() throws SQLException {
        LocalDate from = ConsoleHelper.readDate("Tu ngay (dd/MM/yyyy): ");
        LocalDate to;
        while (true) {
            to = ConsoleHelper.readDate("Den ngay (dd/MM/yyyy): ");
            if (to.isBefore(from)) {
                System.out.println("Ngay ket thuc khong duoc nho hon ngay bat dau!");
            } else {
                break;
            }
        }
        List<Order> rangeOrders = orderService.getOrdersByDateRange(from, to);
        if (rangeOrders.isEmpty()) System.out.println("Khong co hoa don trong khoang thoi gian nay.");
        else rangeOrders.forEach(o -> System.out.println(o.formatInvoice()));
    }

    private void handleAddProduct() throws SQLException {
        String id;
        while (true) {
            id = ConsoleHelper.readCode("Ma giay (khong trung): ");
            if (productService.getProductById(id) != null) {
                System.out.println("Ma giay '" + id + "' da ton tai! Vui long nhap ma khac.");
            } else {
                break;
            }
        }
        String name = ConsoleHelper.readTextLabel("Ten giay: ", 2, 100);
        String brand = ConsoleHelper.readTextLabel("Thuong hieu: ", 1, 50);
        int size = ConsoleHelper.readShoeSize("Size (20 .. 55): ");
        double price = ConsoleHelper.readPrice("Gia ban (> 0 VND): ");
        int qty = ConsoleHelper.readPositiveQuantity("So luong ton kho (> 0): ");

        Product p = new Product(id, name, brand, size, price, qty);
        System.out.println(productService.addProduct(p) ? "Them san pham thanh cong!" : "Them that bai do trung ma!");
    }

    private void handleUpdateProduct() throws SQLException {
        String id = ConsoleHelper.readCode("Nhap ma giay can sua: ");
        Product existing = productService.getProductById(id);
        if (existing == null) {
            System.out.println("Khong tim thay san pham!");
            return;
        }
        String name = ConsoleHelper.readTextLabel("Ten moi (" + existing.getName() + "): ", 2, 100);
        String brand = ConsoleHelper.readTextLabel("Thuong hieu moi (" + existing.getBrand() + "): ", 1, 50);
        int size = ConsoleHelper.readShoeSize("Size moi (20 .. 55): ");
        double price = ConsoleHelper.readPrice("Gia ban moi (> 0 VND): ");
        int qty = ConsoleHelper.readIntInRange("So luong ton kho moi (0 .. 1000000): ", 0, 1000000);

        Product updated = new Product(id, name, brand, size, price, qty);
        System.out.println(productService.updateProduct(updated) ? "Cap nhat thanh cong!" : "Cap nhat that bai!");
    }
}