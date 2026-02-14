package Admin;
public class MarketingEmployee extends Employee {
    
    public MarketingEmployee(String id, String username, String password, String name, String email) {
        super(id, username, password, name, email, TYPE_MARKETING);
    }
    
    @Override
    public String getRole() { 
        return "Marketing Specialist"; 
    }
    
    @Override
    public Employee copy() {
        return new MarketingEmployee(
            getId(), 
            getUsername(), 
            getPassword(), 
            getName(), 
            getEmail()
        );
    }

    public boolean canAccessMarketingReports() {
        return true;
    }
    
    public boolean canManagePromotions() {
        return true;
    }
    
    public boolean canViewCustomerData() {
        return true;
    }
    
    @Override
    public String toString() {
        return super.toString();
    }
}
