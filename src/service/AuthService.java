package service;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;

public class AuthService {
    private List<User> users;
    private int nextUserId = 1;

    public AuthService() {
        this.users = new ArrayList<>();
        seedUsers();
    }

    private void seedUsers() {
        users.add(new User(nextUserId++, "admin", "123456", "Quan Tri Vien", Role.ADMIN, true));
        users.add(new User(nextUserId++, "staff1", "123456", "Nhan Vien Ban Hang", Role.STAFF, true));
        users.add(new User(nextUserId++, "khach1", "123456", "Nguyen Van A", Role.CUSTOMER, true));
    }

    public boolean isUsernameTaken(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password) && u.isActive()) {
                return u;
            }
        }
        return null;
    }

    public boolean registerCustomer(String username, String password, String fullName) {
        if (isUsernameTaken(username)) {
            return false;
        }
        users.add(new User(nextUserId++, username, password, fullName, Role.CUSTOMER, true));
        return true;
    }

    public List<User> getAllUsers() {
        return users;
    }

    public boolean updateUserRoleAndStatus(String username, Role role, boolean active) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                u.setRole(role);
                u.setActive(active);
                return true;
            }
        }
        return false;
    }
}