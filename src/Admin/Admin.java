package Admin;
// GUI imports
import java.util.List;
import java.util.stream.Collectors;

public class Admin extends Employee {
    private static final String ADMIN_TYPE = "admin";
    private DataStore dataStore;
    public Admin(String id, String username, String password, String name, String email) {
        super(id, username, password, name, email, ADMIN_TYPE);
    }

    private DataStore getDataStore() {
        if (dataStore == null) {
            dataStore = DataStore.getInstance();
        }
        return dataStore;
    }

    @Override
    public Employee copy() {
        return new Admin(
            getId(),
            getUsername(),
            getPassword(),
            getName(),
            getEmail()
        );
    }

    @Override
    public String getRole() {
        return "System Administrator";
    }
    
    @Override
    public String getType() {
        return ADMIN_TYPE;
    }

    public boolean addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        return getDataStore().addEmployee(employee);
    }

    public boolean deleteEmployee(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty");
        }
        if (id.equals(getId())) {
            throw new IllegalStateException("Cannot delete your own admin account");
        }
        return getDataStore().deleteEmployee(id);
    }

    public boolean updateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        if (employee.getId().equals(getId()) && !ADMIN_TYPE.equals(employee.getType())) {
            throw new IllegalStateException("Cannot change your own admin status");
        }
        return getDataStore().updateEmployee(employee);
    }

    public List<Employee> listEmployees() {
        return getDataStore().getEmployees().stream()
            .filter(emp -> !ADMIN_TYPE.equalsIgnoreCase(emp.getType()))
            .collect(Collectors.toList());
    }

    public Employee findEmployeeById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return getDataStore().getEmployees().stream()
            .filter(e -> e.getId().equals(id))
            .findFirst()
            .orElse(null);
    }

public List<Employee> searchEmployee(String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
        return getDataStore().getEmployees().stream()
                .filter(emp -> emp != null && !"admin".equalsIgnoreCase(emp.getType()))
                .collect(Collectors.toList());
    }

    String searchTerm = keyword.toLowerCase().trim();

    return getDataStore().getEmployees().stream()
            .filter(emp -> emp != null && !"admin".equalsIgnoreCase(emp.getType()))
            .filter(emp -> (emp.getId() != null && emp.getId().toLowerCase().contains(searchTerm)) ||
                           (emp.getName() != null && emp.getName().toLowerCase().contains(searchTerm)))
            .collect(Collectors.toList());
}

    public boolean changeUsername(String newUsername) {
        if (newUsername == null || newUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        boolean usernameExists = getDataStore().getEmployees().stream()
            .filter(e -> !e.getId().equals(getId()))
            .anyMatch(e -> e.getUsername().equalsIgnoreCase(newUsername));
        if (usernameExists) {
            throw new IllegalArgumentException("Username is already taken");
        }
        this.username = newUsername;
        return getDataStore().updateEmployee(this);
    }
}