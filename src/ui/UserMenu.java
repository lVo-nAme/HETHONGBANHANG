package ui;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderItem;
import model.Product;
import model.User;
import service.OrderService;
import service.ProductService;

public class UserMenu {
    private ProductService productService;
    private OrderService orderService;

    public UserMenu(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    public void show(User customer) {
        while (true) {
            System.out.println("\n");
            System.out.println("+===================================================================+");
            System.out.printf("|                MENU NGUOI MUA HANG %-20s           |\n", customer.getFullName());
            System.out.println("+===================================================================+");
            System.out.println("|  [ 1] Xem thong tin hang hoa & so luong ton kho                   |");
            System.out.println("|  [ 2] Tim kiem du lieu hang hoa                                   |");
            System.out.println("|  [ 3] Loc san pham theo ten & khoang gia ban                      |");
            System.out.println("|  ---------------------------------------------------------------  |");
            System.out.println("|  [ 4] Dat mua hang                                                |");
            System.out.println("|  [ 5] Xem lich su don hang cua toi                                |");
            System.out.println("|  ---------------------------------------------------------------  |");
            System.out.println("|  [ 0] Dang xuat                                                   |");
            System.out.println("+===================================================================+");

            String choice = ConsoleHelper.readNonEmptyString("Chon chuc nang: ");
            try {
                switch (choice) {
                    case "1":
                        printProducts(productService.getAllProducts());
                        break;
                    case "2":
                        String kw = ConsoleHelper.readNonEmptyString("Nhap tu khoa tim kiem (ma, ten, hang): ");
                        printProducts(productService.searchProducts(kw));
                        break;
                    case "3":
                        handleFilterProducts();
                        break;
                    case "4":
                        handleCreateOrder(customer);
                        break;
                    case "5":
                        List<Order> myOrders = orderService.getOrdersByCustomer(customer.getId());
                        if (myOrders.isEmpty()) System.out.println("Ban chua co don hang nao.");
                        else myOrders.forEach(o -> System.out.println(o.formatInvoice()));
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

    private void handleFilterProducts() throws SQLException {
        String nameKw = ConsoleHelper.readOptionalString("Ten san pham (bo trong neu loc tat ca ten): ");
        double minP = ConsoleHelper.readFilterPrice("Gia thap nhat (VND): ");
        double maxP;
        while (true) {
            maxP = ConsoleHelper.readFilterPrice("Gia cao nhat (VND): ");
            if (maxP < minP) {
                System.out.println("Gia cao nhat phai lon hon hoac bang gia thap nhat (" + minP + ")!");
            } else {
                break;
            }
        }
        printProducts(productService.filterProducts(nameKw, minP, maxP));
    }

    private void printProducts(List<Product> list) {
        System.out.println("\n");
        System.out.println("+------------------------------------------------------------------------------------------+");
        System.out.println("|                                    DANH SACH GIAY DEP                                    |");
        System.out.println("+------------------------------------------------------------------------------------------+");
        if (list.isEmpty()) {
            System.out.println("| Khong co san pham phu hop.                                                               |");
            System.out.println("+------------------------------------------------------------------------------------------+");
            return;
        }
        list.forEach(System.out::println);
        System.out.println("+------------------------------------------------------------------------------------------+");
    }

    private void handleCreateOrder(User customer) throws SQLException {
        printProducts(productService.getAllProducts());
        List<OrderItem> cart = new ArrayList<>();

        while (true) {
            String prodId = ConsoleHelper.readNonEmptyString("\nNhap ma giay muon mua (hoac nhap '0' de hoan tat): ");
            if ("0".equals(prodId)) break;

            Product p = productService.getProductById(prodId);
            if (p == null) {
                System.out.println("Khong tim thay ma san pham!");
                continue;
            }
            if (p.getStockQuantity() <= 0) {
                System.out.println("San pham nay da het hang!");
                continue;
            }

            int qty = ConsoleHelper.readPositiveQuantity("Nhap so luong mua (Ton kho: " + p.getStockQuantity() + "): ");
            if (qty > p.getStockQuantity()) {
                System.out.println("So luong vuot qua ton kho hien tai (" + p.getStockQuantity() + ")!");
                continue;
            }

            OrderItem existingItem = null;
            for (OrderItem item : cart) {
                if (item.getProductId().equalsIgnoreCase(p.getId())) {
                    existingItem = item;
                    break;
                }
            }

            if (existingItem != null) {
                int newTotalQty = existingItem.getBuyQuantity() + qty;
                if (newTotalQty > p.getStockQuantity()) {
                    System.out.println("Tong so luong trong gio (" + newTotalQty + ") vuot qua ton kho (" + p.getStockQuantity() + ")!");
                    continue;
                }
                cart.remove(existingItem);
                cart.add(new OrderItem(p.getId(), p.getName(), p.getSize(), newTotalQty, p.getPrice()));
            } else {
                cart.add(new OrderItem(p.getId(), p.getName(), p.getSize(), qty, p.getPrice()));
            }
            System.out.println("Da cap nhat san pham " + p.getName() + " vao gio hang.");
        }

        if (cart.isEmpty()) {
            System.out.println("Gio hang trong, huy dat hang.");
            return;
        }

        Order created = orderService.createOrder(customer, cart);
        System.out.println("\nDat hang thanh cong! Don cho nhan vien duyet:");
        System.out.printf(created.formatInvoice());
        System.out.println("\\_______________________________ Cam on quy khach da mua sam tai cua hang! ______________________________/");
    }
}