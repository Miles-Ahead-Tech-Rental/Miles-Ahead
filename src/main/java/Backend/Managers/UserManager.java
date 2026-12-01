package Backend.Managers;

import Backend.Entity.User;

import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private final List<User> users = new ArrayList<>();
    private int nextUserId = 1;

    // Returns the next available auto-incremented User ID
    public int getNextUserId() {
        return nextUserId;
    }

    // Adds a user whose ID, email, and username are not already taken
    public boolean addUser(User newUser) {
        if (newUser == null || isBlank(newUser.getEmail()) || isBlank(newUser.getUsername())
                || isBlank(newUser.getPassword())) {
            System.out.println("User information is incomplete");
            return false;
        }
        if (findUserById(newUser.getUserId()) != null) {
            System.out.println("User ID is already in use");
            return false;
        }
        if (findUserByEmail(newUser.getEmail()) != null) {
            System.out.println("Email is already in use");
            return false;
        }
        if (findUserByUsername(newUser.getUsername()) != null) {
            System.out.println("Username is already in use");
            return false;
        }
        users.add(newUser);
        if (newUser.getUserId() >= nextUserId) {
            nextUserId = newUser.getUserId() + 1;
        }
        return true;
    }

    public boolean removeUserByEmail(String email) {
        return removeUser(findUserByEmail(email));
    }

    public boolean removeUserByUsername(String username) {
        return removeUser(findUserByUsername(username));
    }

    public User findUserById(int userId) {
        for (User user : users) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    public User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email.trim())) {
                return user;
            }
        }
        return null;
    }

    public User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                return user;
            }
        }
        return null;
    }

    // Returns the matching user, or null if the username or password is wrong
    public User login(String username, String password) {
        User user = findUserByUsername(username);
        if (user == null || password == null || !user.checkPassword(password, user.getPassword())) {
            return null;
        }
        return user;
    }

    // Returns a read-only copy of the user list
    public List<User> getUsers() {
        return List.copyOf(users);
    }

    public void getAllUsers() {
        for (User user : users) {
            System.out.println("------------------------");
            System.out.println(user);
            System.out.println("------------------------");
        }
    }

    private boolean removeUser(User user) {
        if (user == null) {
            System.out.println("User not found");
            return false;
        }
        users.remove(user);
        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}