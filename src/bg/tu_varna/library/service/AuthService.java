/**
 * Manages user authentication and authorization.
 * Supports login, logout, and admin privilege checks.
 */


package bg.tu_varna.library.service;

import bg.tu_varna.library.domain.User;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private final Map<String, User> users = new HashMap<>();
    private User currentUser;

    public AuthService() {
        users.put("admin", new User("admin", "i<3c++", true));
    }

    public boolean login(String username, String password) {
        if (currentUser != null) {
            return false;
        }
        User user = users.get(username);
        if (user == null || !user.getPassword().equals(password)) {
            return false;
        }
        currentUser = user;
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean addUser(String username, String password) {
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, new User(username, password, false));
        return true;
    }

    public boolean removeUser(String username) {
        if (!users.containsKey(username) || username.equals("admin")) {
            return false;
        }
        users.remove(username);
        return true;
    }
}
