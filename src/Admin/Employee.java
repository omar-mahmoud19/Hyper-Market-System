package Admin;


public abstract class Employee extends BaseUser {  
    protected String employeeType;
    
    public static final String TYPE_ADMIN = "admin";
    public static final String TYPE_MARKETING = "marketing";
    public static final String TYPE_INVENTORY = "inventory";
    public static final String TYPE_SELLER = "seller";

    public Employee(String id, String username, String password, String name, String email, String employeeType) {
        super(id, username, password, name, email); 
        if (employeeType == null || employeeType.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee type cannot be null or empty");
        }
        this.employeeType = employeeType.trim().toLowerCase();
    }


    public abstract String getRole();
    
    public String getType() {
        return employeeType;
    }
    

    public String getEmployeeType() {
        return getType();
    }
    
    public void setEmployeeType(String employeeType) {
        if (employeeType == null || employeeType.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee type cannot be null or empty");
        }
        this.employeeType = employeeType.trim().toLowerCase();
    }
    
    public boolean isAdmin() {
        return TYPE_ADMIN.equals(employeeType);
    }
    

    public boolean changePassword(String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        this.password = newPassword;
        return true;
    }
    
    public boolean validatePassword(String password) {
        return this.password.equals(password);
    }

    @Override
    public String toString() {
        return String.format("%s,%s,%s,%s,%s,%s", 
            id, username, password, name, email, employeeType);
    }
    
    public String toDisplayString() {
        return String.format("ID: %s\nName: %s\nRole: %s\nEmail: %s\nType: %s",
            id, name, getRole(), email, employeeType);
    }
    
    public abstract Employee copy();
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return id.equals(employee.id) && 
               username.equals(employee.username) &&
               employeeType.equals(employee.employeeType);
    }
    
    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + username.hashCode();
        result = 31 * result + employeeType.hashCode();
        return result;
    }
}

