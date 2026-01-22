/**
 * Represents a system user.
 * Stores credentials and role information.
 */


package bg.tu_varna.library.domain;

public class User {

    private final String username;
    private final String password;
    private final boolean admin;

    public User(String username, String password, boolean admin) {
        this.username = username;
        this.password = password;
        this.admin = admin;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean isAdmin() {
        return admin;
    }
}
