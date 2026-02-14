package Admin;
// GUI imports
import GUI.AdminView;
import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private final Admin admin;
    private final AdminView view;

    public AdminController(Admin admin) {
        this.admin = admin;
        this.view = new AdminView(this);
    }

    public void showView() {
        view.setVisible(true);
    }

    public boolean handleAddEmployee(String id, String username, String password, String name, String email, String type) {
        try {
            // Validate inputs
            if (id == null || id.trim().isEmpty() || 
                username == null || username.trim().isEmpty() || 
                password == null || password.trim().isEmpty() || 
                name == null || name.trim().isEmpty() || 
                email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("All fields are required");
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format");
            }

            List<Employee> allEmployees = DataStore.getInstance().getEmployees();
            for (Employee emp : allEmployees) {
                if (emp.getId().equalsIgnoreCase(id)) {
                    throw new IllegalArgumentException("Employee ID already exists");
                }
                if (emp.getUsername().equalsIgnoreCase(username)) {
                    throw new IllegalArgumentException("Username already exists");
                }
            }

            Employee newEmployee = createEmployeeByType(id, username, password, name, email, type);

            boolean success = admin.addEmployee(newEmployee);
            if (!success) {
                throw new Exception("Failed to add employee to the system");
            }
            
            JOptionPane.showMessageDialog(view, 
                "Employee added successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            view.refreshEmployeeTable();
            return true;
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(view, 
                e.getMessage(), 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error adding employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private Employee createEmployeeByType(String id, String username, String password, 
                                        String name, String email, String type) 
                                        throws IllegalArgumentException {
        EmployeeType empType = EmployeeType.fromString(type);
        if (empType == null) {
            throw new IllegalArgumentException("Invalid employee type: " + type);
        }
        
        switch (empType) {
            case ADMIN -> {
                return new Admin(id, username, password, name, email);
            }
            case MARKETING -> {
                return new MarketingEmployee(id, username, password, name, email);
            }
            case INVENTORY -> {
                return new InventoryEmployee(id, username, password, name, email);
            }
            case SELLER -> {
                return new Seller(id, username, password, name, email);
            }
            default -> throw new IllegalArgumentException("Unsupported employee type: " + type);
        }
    }

    public boolean handleDeleteEmployee(String id) {
        try {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Employee ID is required");
            }

            if (id.equals(admin.getId())) {
                throw new IllegalStateException("Cannot delete your own account!");
            }

            Employee empToDelete = admin.findEmployeeById(id);
            if (empToDelete == null) {
                throw new IllegalArgumentException("Employee not found with ID: " + id);
            }

            int confirm = JOptionPane.showConfirmDialog(view,
                String.format("<html><body><p style='width: 300px;'>" +
                    "Are you sure you want to delete this employee?<br><br>" +
                    "<b>ID:</b> %s<br>" +
                    "<b>Name:</b> %s<br>" +
                    "<b>Role:</b> %s</p></body></html>",
                    empToDelete.getId(),
                    empToDelete.getName(),
                    empToDelete.getType()),
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = admin.deleteEmployee(id);
                if (!success) {
                    throw new Exception("Failed to delete employee from the system");
                }
                
                JOptionPane.showMessageDialog(view, 
                    "Employee deleted successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                view.refreshEmployeeTable();
                return true;
            }
            return false;
            
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(view, 
                e.getMessage(), 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error deleting employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean handleUpdateEmployee(String id, String username, String password, 
                                      String name, String email, String type) {
        try {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Employee ID is required");
            }

            Employee empToUpdate = admin.findEmployeeById(id);
            if (empToUpdate == null) {
                throw new IllegalArgumentException("Employee not found with ID: " + id);
            }

            if (empToUpdate.getId().equals(admin.getId()) && 
                !type.equalsIgnoreCase(empToUpdate.getType())) {
                throw new IllegalStateException("Cannot change your own employee type");
            }

            if (username != null && !username.trim().isEmpty()) {
                List<Employee> allEmployees = DataStore.getInstance().getEmployees();
                for (Employee e : allEmployees) {
                    if (!e.getId().equals(id) && e.getUsername().equalsIgnoreCase(username)) {
                        throw new IllegalArgumentException("Username already taken by another employee");
                    }
                }
                empToUpdate.setUsername(username);
            }
            
            if (password != null && !password.trim().isEmpty()) {
                empToUpdate.setPassword(password);
            }
            
            if (name != null && !name.trim().isEmpty()) {
                empToUpdate.setName(name);
            }
            
            if (email != null && !email.trim().isEmpty()) {
                if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    throw new IllegalArgumentException("Invalid email format");
                }
                empToUpdate.setEmail(email);
            }
            
            if (type != null && !type.trim().isEmpty()) {
                empToUpdate.setEmployeeType(type);
            }

            boolean success = admin.updateEmployee(empToUpdate);
            if (!success) {
                throw new Exception("Failed to update employee in the system");
            }
            
            JOptionPane.showMessageDialog(view, 
                "Employee updated successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            view.refreshEmployeeTable();
            return true;
            
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(view, 
                e.getMessage(), 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error updating employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public List<Employee> handleSearchEmployee(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return handleListEmployees();
            }

            return new ArrayList<>(admin.searchEmployee(keyword));
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error searching employees: " + e.getMessage(), 
                "Search Error", 
                JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    public List<Employee> handleListEmployees() {   
        try {
            return new ArrayList<>(admin.listEmployees());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error retrieving employee list: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    public boolean handleChangePassword(String currentPassword, String newPassword, String confirmPassword) {
        try {
            if (currentPassword == null || currentPassword.trim().isEmpty()) {
                throw new IllegalArgumentException("Current password is required");
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                throw new IllegalArgumentException("New password is required");
            }
            if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
                throw new IllegalArgumentException("Please confirm your new password");
            }
            
            if (!admin.getPassword().equals(currentPassword)) {
                throw new SecurityException("Current password is incorrect");
            }

            if (currentPassword.equals(newPassword)) {
                throw new IllegalArgumentException("New password must be different from current password");
            }

            if (newPassword.length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters long");
            }

            boolean success = admin.changePassword(newPassword);
            if (!success) {
                throw new Exception("Failed to update password in the system");
            }
            
            JOptionPane.showMessageDialog(view, 
                "Password changed successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            return true;
            
        } catch (IllegalArgumentException | SecurityException e) {
            JOptionPane.showMessageDialog(view, 
                e.getMessage(), 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error changing password: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean handleChangeUsername(String newUsername) {
        try {
            if (newUsername == null || newUsername.trim().isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }

            if (newUsername.length() < 4) {
                throw new IllegalArgumentException("Username must be at least 4 characters long");
            }

            if (!newUsername.matches("^[a-zA-Z0-9_.-]+$")) {
                throw new IllegalArgumentException("Username can only contain letters, numbers, dots, hyphens, and underscores");
            }

            List<Employee> allEmployees = DataStore.getInstance().getEmployees();
            for (Employee emp : allEmployees) {
                if (!emp.getId().equals(admin.getId()) && 
                    emp.getUsername().equalsIgnoreCase(newUsername)) {
                    throw new IllegalArgumentException("Username is already taken");
                }
            }

            boolean success = admin.changeUsername(newUsername);
            if (!success) {
                throw new Exception("Failed to update username in the system");
            }
            
            JOptionPane.showMessageDialog(view, 
                "Username changed successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            return true;
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(view, 
                e.getMessage(), 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, 
                "Error changing username: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    // Getters
    public Admin getAdmin() {
        return admin;
    }
    
    public List<Employee> getAllEmployees() {
        return handleListEmployees();
    }
}