package sales;


public class OrderItem {

    private final Product product; 
    private final int quantity;   

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

  
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return product.getName() + " x " + quantity + " = " + getSubtotal();
    }
}
