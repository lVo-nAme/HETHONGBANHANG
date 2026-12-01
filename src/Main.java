import model.User;
import service.AuthService;
import service.OrderService;
import service.ProductService;
import ui.AdminMenu;
import ui.AuthMenu;
import ui.ConsoleHelper;
import ui.StaffMenu;
import ui.UserMenu;

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        ProductService productService = new ProductService();
        OrderService orderService = new OrderService(productService);

        AuthMenu authMenu = new AuthMenu(authService);
        UserMenu userMenu = new UserMenu(productService, orderService);
        StaffMenu staffMenu = new StaffMenu(productService, orderService);
        AdminMenu adminMenu = new AdminMenu(productService, orderService, authService);

        while (true) {
            System.out.println("");
            System.out.println("");
            System.out.println("+-------------------------------------------+");
            System.out.println("| HE THONG BAN GIAY DEP                     |");
            System.out.println("+-------------------------------------------+");
            System.out.println("| 1. Dang nhap                              |");
            System.out.println("+-------------------------------------------+");
            // System.out.println("| 2. Dang ky tai khoan Khach hang           |");
            // System.out.println("+-------------------------------------------+");
            System.out.println("| 0. Thoat                                  |");
            System.out.println("+-------------------------------------------+");

            String choice = ConsoleHelper.readNonEmptyString("Chon: ");
            switch (choice) {
                case "1":
                    User loggedIn = authMenu.showLoginScreen();
                    if (loggedIn != null) {
                        switch (loggedIn.getRole()) {
                            case ADMIN:
                                adminMenu.show(loggedIn);
                                break;
                            case STAFF:
                                staffMenu.show(loggedIn);
                                break;
                            case CUSTOMER:
                                userMenu.show(loggedIn);
                                break;
                        }
                    }
                    break;
                case "2":
                    authMenu.showRegisterScreen();
                    break;
                case "0":
                    System.out.println("Tam biet!");
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
}