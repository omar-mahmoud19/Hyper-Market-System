package Admin;

public class Seller extends Employee {
    private double totalSales;
    private int transactionsCount;
    
    public Seller(String id, String username, String password, String name, String email) {
        super(id, username, password, name, email, TYPE_SELLER);
        this.totalSales = 0.0;
        this.transactionsCount = 0;
    }
    
    @Override
    public String getRole() { 
        return "Sales Associate"; 
    }
    
    @Override
    public Employee copy() {
        Seller copy = new Seller(
            getId(), 
            getUsername(), 
            getPassword(), 
            getName(), 
            getEmail()
        );
        copy.totalSales = this.totalSales;
        copy.transactionsCount = this.transactionsCount;
        return copy;
    }
    
    public void recordSale(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Sale amount cannot be negative");
        }
        this.totalSales += amount;
        this.transactionsCount++;
    }
    
    public double getTotalSales() {
        return totalSales;
    }
    
    public int getTransactionsCount() {
        return transactionsCount;
    }
    
    public double getAverageSale() {
        return transactionsCount > 0 ? totalSales / transactionsCount : 0.0;
    }
    
    public boolean canProcessReturns() {
        return true;
    }
    
    public boolean canApplyDiscounts() {
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("Seller{id='%s', name='%s', email='%s', totalSales=%.2f, transactions=%d}", 
            getId(), getName(), getEmail(), totalSales, transactionsCount);
    }
}
