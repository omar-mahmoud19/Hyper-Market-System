package User;

public class User {
    private final int id;
    private String name;
    private final String username;
    private String password;
    private final String role;
    private String phone;
    private String email;

    public User(int id, String name, String username, String password, 
                String role, String phone, String email) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.email = email;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setPassword(String password) { this.password = password; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }

    public String toFileString() {
        return id + "|" + name + "|" + username + "|" + password + "|" + 
               role + "|" + phone + "|" + email;
    }

    public static User fromFileLine(String line) {
        try {
            String[] parts = line.split("\\|");

            System.out.println("Parsing line: " + line);
            System.out.println("Parts count: " + parts.length);
            
            if (parts.length >= 7) {
                User user = new User(
                    Integer.parseInt(parts[0].trim()), 
                    parts[1].trim(),                    
                    parts[2].trim(),                    
                    parts[3].trim(),                   
                    parts[4].trim(),                   
                    parts[5].trim(),                   
                    parts[6].trim()                    
                );
                System.out.println(" Parsed user: " + user.getUsername());
                return user;
            } else {
                System.out.println(" Invalid format - expected 7 parts, got " + parts.length);
            }
        } catch (Exception e) {
            System.out.println(" Error parsing user: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void displayInfo() {
        System.out.println("\n========== User Information ==========");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Username: " + username);
        System.out.println("Role: " + role);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("=======================================");
    }
}