package sales;

public class Product {

    private final String id;
    private final String name;
    private final double price;
    private int quantity; 

    public Product(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; } // Getter للكمية

    public void setQuantity(int quantity) { this.quantity = quantity; } // Optional

    @Override
    public String toString() {
        return name + " - " + price + " - " + quantity;
    }
}
