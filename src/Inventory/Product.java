package Inventory;

public class Product {
    private String name;
    private String productID;
    private String category;
    private double price;
    private int quantity;
    private String expiryDate;
    private int alertThreshold;
    private String addedBy;

    public Product(String name, String productID, String category, double price, int quantity,
                   String expiryDate, int alertThreshold, String addedBy) {
        this.name = name;
        this.productID = productID;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.alertThreshold = alertThreshold;
        this.addedBy = addedBy;
    }

    // Getters
    public String getName() { return name; }
    public String getProductID() { return productID; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }
    public int getAlertThreshold() { return alertThreshold; }
    public String getAddedBy() { return addedBy; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setProductID(String productID) { this.productID = productID; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public void setAlertThreshold(int alertThreshold) { this.alertThreshold = alertThreshold; }
    public void setAddedBy(String addedBy) { this.addedBy = addedBy; }

    @Override
    public String toString() {
        return name + "," + productID + "," + category + "," + price + "," + quantity + "," +
                expiryDate + "," + alertThreshold + "," + addedBy;
    }
}