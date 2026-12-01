package ui;

import model.User;
import service.AuthService;

public class AuthMenu {
    private AuthService authService;

    public AuthMenu(AuthService authService) {
        this.authService = authService;
    }

    public User showLoginScreen() {
        System.out.println("\n--- DANG NHAP HE THONG ---");
        System.out.println("(Goi y: Admin = admin/123456 | Staff = staff1/123456 | Khach = khach1/123456)");
        String username = ConsoleHelper.readNonEmptyString("Ten dang nhap: ");
        String password = ConsoleHelper.readNonEmptyString("Mat khau: ");

        User user = authService.login(username, password);
        if (user == null) {
            System.out.println("Sai ten dang nhap, mat khau hoac tai khoan bi khoa!");
            return null;
        }
        System.out.println("Dang nhap thanh cong! Xin chao " + user.getFullName() + " [" + user.getRole() + "]");
        return user;
    }

    public void showRegisterScreen() {
        System.out.println("\n--- DANG KY TAI KHOAN KHACH HANG ---");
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
    }
}