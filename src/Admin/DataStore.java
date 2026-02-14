package Admin;
import java.io.*;
import java.util.ArrayList;

public class DataStore {
    private static DataStore instance;
    private final ArrayList<Employee> employees;
    private final String employeesFile = "src/data/employees.txt";

    private DataStore() {
        employees = new ArrayList<>();
        loadEmployees();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
            instance.initializeDefaultAdmin();
        }
        return instance;
    }

    private void initializeDefaultAdmin() {
        boolean hasAdmin = employees.stream()
            .anyMatch(e -> "admin".equalsIgnoreCase(e.getType()));
            
        if (!hasAdmin) {
            Employee defaultAdmin = new Admin("ADM001", "admin", "admin123", 
                "System Admin", "admin@system.com");
            employees.add(defaultAdmin);
            saveEmployees();
        }
    }

    private void loadEmployees() {
        try {
            File file = new File(employeesFile);
            if (!file.exists()) {
                File parentDir = file.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                file.createNewFile();
                return;
            }

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    
                    String[] data = line.split(",", -1);
                    if (data.length >= 6) {
                        try {
                            String id = data[0].trim();
                            String username = data[1].trim();
                            String password = data[2];
                            String name = data[3].trim();
                            String email = data[4].trim();
                            String type = data[5].trim().toLowerCase();
                            
                            Employee emp = createEmployeeByType(id, username, password, name, email, type);
                            if (emp != null) {
                                employees.add(emp);
                            }
                        } catch (Exception ex) {
                            System.err.println("Error parsing employee record: " + ex.getMessage());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading employees: " + e.getMessage());
        }
    }

    private Employee createEmployeeByType(String id, String username, String password, 
                                         String name, String email, String type) {
        switch (type.toLowerCase()) {
            case "admin" -> {
                return new Admin(id, username, password, name, email);
            }
            case "marketing" -> {
                return new MarketingEmployee(id, username, password, name, email);
            }
            case "inventory" -> {
                return new InventoryEmployee(id, username, password, name, email);
            }
            case "seller" -> {
                return new Seller(id, username, password, name, email);
            }
            default -> {
                System.err.println("Unknown employee type: " + type);
                return null;
            }
        }
    }

    private void saveEmployees() {
        try {
            File file = new File(employeesFile);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (Employee emp : employees) {
                    bw.write(emp.toString());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving employees: " + e.getMessage());
        }
    }

    public boolean addEmployee(Employee e) {
        if (e == null) {
            return false;
        }
        
        // Check for duplicate ID
        for (Employee emp : employees) {
            if (emp.getId().equals(e.getId())) {
                return false;
            }
        }
        
        employees.add(e);
        saveEmployees();
        return true;
    }

    public boolean deleteEmployee(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(id)) {
                employees.remove(i);
                saveEmployees();
                return true;
            }
        }
        return false;
    }

    public boolean updateEmployee(Employee e) {
        if (e == null) {
            return false;
        }
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(e.getId())) {
                employees.set(i, e);
                saveEmployees();
                return true;
            }
        }
        return false;
    }

    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    public Employee findEmployeeByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        
        for (Employee emp : employees) {
            if (emp.getUsername().equalsIgnoreCase(username)) {
                return emp;
            }
        }
        return null;
    }

    public Employee findEmployeeById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        
        for (Employee emp : employees) {
            if (emp.getId().equals(id)) {
                return emp;
            }
        }
        return null;
    }

    public ArrayList<Employee> getNonAdminEmployees() {
        ArrayList<Employee> nonAdmins = new ArrayList<>();
        for (Employee emp : employees) {
            if (!"admin".equalsIgnoreCase(emp.getType())) {
                nonAdmins.add(emp);
            }
        }
        return nonAdmins;
    }

    // Clear all data 
    public void clear() {
        employees.clear();
        saveEmployees();
    }
}