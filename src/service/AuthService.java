package service;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.List;
import model.Role;
import model.User;

public class AuthService {
    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public boolean isUsernameTaken(String username) throws SQLException {
        return userDAO.findByUsername(username) != null;
    }

    public User login(String username, String password) throws SQLException {
        User u = userDAO.findByUsername(username);
        if (u != null && u.getPassword().equals(password) && u.isActive()) {
            return u;
        }
        return null;
    }

    public boolean registerCustomer(String username, String password, String fullName) throws SQLException {
        if (isUsernameTaken(username)) {
            return false;
        }
        User newUser = new User(0, username, password, fullName, Role.CUSTOMER, true);
        return userDAO.insert(newUser);
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    public boolean updateUserRoleAndStatus(String username, Role role, boolean active) throws SQLException {
        return userDAO.updateRoleAndStatus(username, role, active);
    }
}