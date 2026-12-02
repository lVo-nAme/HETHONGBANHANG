package ui;

import java.sql.SQLException;
import model.User;
import service.AuthService;

public class AuthMenu {
    private AuthService authService;

    public AuthMenu(AuthService authService) {
        this.authService = authService;
    }

    public User showLoginScreen() {
        System.out.println("");
        System.out.println("");
        System.out.println("--------------------------------------------------------------");
        System.out.println("                     DANG NHAP HE THONG                       ");
        System.out.println("--------------------------------------------------------------");
        String username = ConsoleHelper.readNonEmptyString("Ten dang nhap: ");
        String password = ConsoleHelper.readNonEmptyString("Mat khau: ");
        System.out.println("--------------------------------------------------------------");

        try {
            User user = authService.login(username, password);
            if (user == null) {
                System.out.println("Sai ten dang nhap, mat khau hoac tai khoan bi khoa!");
                System.out.println("--------------------------------------------------------------");
                return null;
            }
            System.out.println("Dang nhap thanh cong! Xin chao " + user.getFullName() + " [" + user.getRole() + "]");
            System.out.println("--------------------------------------------------------------");
            return user;
        } catch (SQLException e) {
            System.out.println("Loi ket noi CSDL khi dang nhap: " + e.getMessage());
            System.out.println("--------------------------------------------------------------");
            return null;
        }
    }

    public void showRegisterScreen() {
        System.out.println("\n--- DANG KY TAI KHOAN KHACH HANG ---");
        try {
            String username;
            while (true) {
                username = ConsoleHelper.readCode("Ten dang nhap moi: ");
                if (authService.isUsernameTaken(username)) {
                    System.out.println("Ten dang nhap da ton tai! Vui long chon ten khac.");
                } else {
                    break;
                }
            }
            String password = ConsoleHelper.readPassword("Mat khau (>= 4 ky tu, khong khoang trang): ");
            String fullName = ConsoleHelper.readTextLabel("Ho va ten: ", 2, 80);

            boolean ok = authService.registerCustomer(username, password, fullName);
            System.out.println(ok ? "Dang ky thanh cong! Ban co the dang nhap ngay."
                              : "Dang ky that bai do trung ten dang nhap!");
        } catch (SQLException e) {
            System.out.println("Loi CSDL khi dang ky: " + e.getMessage());
        }
    }
}