import java.io.*;
import java.util.ArrayList;
import java.util.List;

class UserManager implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<User> users = new ArrayList<>();
    private static final String USER_FILE = "users.ser";

    public void register(User user) {
        users.add(user);
        save();
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) return u;
        }
        return null;
    }

    private void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            out.writeObject(this);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static UserManager load() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            return (UserManager) in.readObject();
        } catch (Exception e) {
            UserManager manager = new UserManager();
            manager.register(new User("admin", "1234")); // Default account
            return manager;
        }
    }
}