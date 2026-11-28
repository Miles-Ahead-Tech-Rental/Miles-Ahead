package Backend.Managers;

import Backend.Entity.User;

public class UserManager {
    final private static int DEFAULT_SIZE = 100;
    private static User[] users = new User[DEFAULT_SIZE];

    // Methods
    public void addUser(User newUser) {
        for (User user: users) {
            if (user != null) {
                user = newUser;
                break;
            }
        }
        System.out.println("User array is full");
    }

    public void removeUserByEmail(String email) {
        for (User user: users) {
            if (user != null) {
                if (email.equals(user.getEmail())) {
                    user = null;
                    break;
                }
            }
            System.out.println("User not found");
        }
    }

    public void removeUserByUsername(String username) {
        for (User user: users) {
            if (user != null) {
                if (username.equals(user.getUsername())) {
                    user = null;
                    break;
                }
            }
            System.out.println("User not found");
        }
    }

    public void getAllUsers() {
        for (User user: users) {
            if (user != null) {
                System.out.println("------------------------");
                System.out.println(user);
                System.out.println("------------------------");
            }
        }
    }













}
