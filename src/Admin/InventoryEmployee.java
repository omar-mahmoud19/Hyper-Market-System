package Admin;

public class InventoryEmployee extends Employee {

    public InventoryEmployee(String id, String username, String password, String name, String email) {
        super(id, username, password, name, email, TYPE_INVENTORY);
    }
    
    @Override
    public String getRole() { 
        return "Inventory Specialist"; 
    }
    
    @Override
    public Employee copy() {
        return new InventoryEmployee(
            getId(), 
            getUsername(), 
            getPassword(), 
            getName(), 
            getEmail()
        );
    }

    public boolean canManageInventory() {
        return true;
    }
        public boolean canUpdateStock() {
        return true;
    }
    
    public boolean canViewInventoryReports() {
        return true;
    }

    public boolean canManageSuppliers() {
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("InventoryEmployee{id='%s', name='%s', email='%s'}", 
            getId(), getName(), getEmail());
    }
}
