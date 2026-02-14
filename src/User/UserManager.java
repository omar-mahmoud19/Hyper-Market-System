package User;
import java.io.*;
import java.util.*;

public class UserManager {
    private final String filename = "src/data/users.txt";
    private User currentUser = null;
    private final UserHistory userHistory;

    public UserManager() {
        userHistory = new UserHistory();
    }

    private ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(filename);

        if (!file.exists()) {
            System.out.println(" Error: user.txt file not found!");
            System.out.println("Please create user.txt file in the project directory.");
            return users;
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    User user = User.fromFileLine(line);
                    if (user != null) {
                        users.add(user);
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return users;
    }

    private void saveUsers(ArrayList<User> users) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(filename));
            for (User user : users) {
                writer.println(user.toFileString());
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    public boolean login(String username, String password) {
        ArrayList<User> users = loadUsers();

        for (User user : users) {
            if (user.getUsername().equals(username) && 
                user.getPassword().equals(password)) {
                currentUser = user;
                System.out.println("\n Login Successful! Welcome " + user.getName());
                userHistory.addHistory(user.getId(), user.getUsername(), 
                                      "LOGIN", "Logged in successfully");
                return true;
            }
        }

        System.out.println("\n Login Failed! Invalid username or password.");
        return false;
    }

    public void logout() {
        if (currentUser != null) {
            userHistory.addHistory(currentUser.getId(), currentUser.getUsername(),
                                  "LOGOUT", "Logged out successfully");
            System.out.println("\n Goodbye " + currentUser.getName() + "!");
            currentUser = null;
        }
    }

    public boolean updateProfile(String newName, String newPhone, String newEmail) {
        if (currentUser == null) {
            System.out.println("\n Please login first!");
            return false;
        }

        String oldData = "Name: " + currentUser.getName() + 
                        ", Phone: " + currentUser.getPhone() + 
                        ", Email: " + currentUser.getEmail();

        currentUser.setName(newName);
        currentUser.setPhone(newPhone);
        currentUser.setEmail(newEmail);

        ArrayList<User> users = loadUsers();
        for (User user : users) {
            if (user.getId() == currentUser.getId()) {
                user.setName(newName);
                user.setPhone(newPhone);
                user.setEmail(newEmail);
                break;
            }
        }
        saveUsers(users);

        String newData = "Name: " + newName + ", Phone: " + newPhone + ", Email: " + newEmail;
        userHistory.addHistory(currentUser.getId(), currentUser.getUsername(),
                              "UPDATE_PROFILE", 
                              "Changed from [" + oldData + "] to [" + newData + "]");

        System.out.println("\n Profile updated successfully!");
        return true;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            System.out.println("\n Please login first!");
            return false;
        }

        if (!currentUser.getPassword().equals(oldPassword)) {
            System.out.println("\n Old password is incorrect!");
            return false;
        }

        currentUser.setPassword(newPassword);

        ArrayList<User> users = loadUsers();
        for (User user : users) {
            if (user.getId() == currentUser.getId()) {
                user.setPassword(newPassword);
                break;
            }
        }
        saveUsers(users);

        userHistory.addHistory(currentUser.getId(), currentUser.getUsername(),
                              "CHANGE_PASSWORD", "Password changed successfully");

        System.out.println("\n Password changed successfully!");
        return true;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public UserHistory getUserHistory() {
        return userHistory;
    }

    public void showRoleMenu() {
        if (!isLoggedIn()) {
            System.out.println("\n Please login first!");
            return;
        }

        String role = currentUser.getRole();
        System.out.println("\n========== " + role + " Menu ==========");

        if (role.equals("ADMIN")) {
            System.out.println("1. Manage Employees");
            System.out.println("2. View Reports");
            System.out.println("3. System Settings");
        }
        else if (role.equals("MARKETING")) {
            System.out.println("1. Make Product Reports");
            System.out.println("2. Create Special Offers");
            System.out.println("3. View Sales Data");
        }
        else if (role.equals("INVENTORY")) {
            System.out.println("1. Manage Products");
            System.out.println("2. Check Stock Levels");
            System.out.println("3. Manage Returns/Damages");
        }
        else if (role.equals("SELLER")) {
            System.out.println("1. Search Products");
            System.out.println("2. Make Order");
            System.out.println("3. Cancel Order");
        }   

        System.out.println("4. Update Profile");
        System.out.println("5. Change Password");
        System.out.println("6. View My History");
        System.out.println("7. Logout");
        System.out.println("=======================================");
    }
}