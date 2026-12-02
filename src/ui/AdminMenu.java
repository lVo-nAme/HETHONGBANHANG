package ui;

import java.sql.SQLException;
import java.util.List;
import model.Role;
import model.User;
import service.AuthService;
import service.OrderService;
import service.ProductService;

public class AdminMenu extends StaffMenu {
    private AuthService authService;

    public AdminMenu(ProductService productService, OrderService orderService, AuthService authService) {
        super(productService, orderService);
        this.authService = authService;
    }

    @Override
    public void show(User admin) {
        while (true) {
            System.out.println("");
            System.out.println("");
            System.out.println("+------------------------------------------------------------------------------------------+");
            System.out.printf("|                 MENU QUAN TRI VIEN / ADMIN %-30s                |\n", admin.getFullName());
            System.out.println("+------------------------------------------------------------------------------------------+");
            System.out.println("| 1. Vao toan bo nghiep vu Ban hang & Kho                                                  |");
            System.out.println("| 2. Xem danh sach tai khoan nguoi dung                                                    |");
            System.out.println("| 3. Cap nhat quyen (Role) & trang thai tai khoan                                          |");
            System.out.println("| 0. Dang xuat                                                                             |");
            System.out.println("+------------------------------------------------------------------------------------------+");

            String choice = ConsoleHelper.readNonEmptyString("Chon chuc nang: ");
            try {
                switch (choice) {
                    case "1":
                        super.show(admin);
                        break;
                    case "2":
                        List<User> users = authService.getAllUsers();
                        System.out.println("+============================================================================================+");
                        System.out.println("|                                   DANH SACH TAI KHOAN                                      |");
                        System.out.println("+============================================================================================+");
                        for (User u : users) {
                            System.out.printf("| ID: %-3d | User: %-12s | Ten: %-22s | Role: %-8s | Active: %s |\n",
                                    u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.isActive());
                        }
                        System.out.println("+============================================================================================+");
                        break;
                    case "3":
                        handleUpdateUser();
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

    private void handleUpdateUser() throws SQLException {
        String username = ConsoleHelper.readCode("Nhap username can cap nhat: ");
        System.out.println("Chon Role: 1. CUSTOMER | 2. STAFF | 3. ADMIN");
        String rChoice = ConsoleHelper.readNonEmptyString("Chon (1/2/3): ");
        Role role;
        switch (rChoice) {
            case "2":
                role = Role.STAFF;
                break;
            case "3":
                role = Role.ADMIN;
                break;
            default:
                role = Role.CUSTOMER;
                break;
        }
        String actChoice;
        while (true) {
            actChoice = ConsoleHelper.readNonEmptyString("Kich hoat tai khoan? (y/n): ");
            if ("y".equalsIgnoreCase(actChoice) || "n".equalsIgnoreCase(actChoice)) {
                break;
            }
            System.out.println("Chi duoc nhap 'y' hoac 'n'!");
        }
        boolean active = "y".equalsIgnoreCase(actChoice);

        System.out.println(authService.updateUserRoleAndStatus(username, role, active)
                ? "Cap nhat tai khoan thanh cong!" : "Khong tim thay username!");
    }
}