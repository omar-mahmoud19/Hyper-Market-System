package sales;
// Utils imports
import java.util.ArrayList;
import java.util.Date;


public class SalesOrder {

    private final String orderId;       
    private final String sellerId;      
    private final ArrayList<OrderItem> items; 
    private double totalPrice;         
    private final String date;                
    private String status;              


    public SalesOrder(String orderId, String sellerId) {
        this.orderId = orderId;
        this.sellerId = sellerId;
        this.items = new ArrayList<>();
        this.date = new Date().toString();
        this.status = "completed";
        this.totalPrice = 0;
    }

    
    public void addItem(OrderItem i) {
        items.add(i);
        calculateTotal();
    }


    public void removeItem(String productId) {
        items.removeIf(i -> i.getProduct().getId().equals(productId));
        calculateTotal();
    }

 
    public void calculateTotal() {
        totalPrice = 0;
        for (OrderItem i : items) {
            totalPrice += i.getSubtotal();
        }
    }

   
    public void cancelOrder() {
        this.status = "canceled";
    }

  
   
    public String getOrderId() {
        return orderId;
    }

   
    public String getSellerId() {
        return sellerId;
    }


    public ArrayList<OrderItem> getItems() {
        return items;
    }

  
    public double getTotalPrice() {
        return totalPrice;
    }

 
    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Order ID: " + orderId +
                ", Seller: " + sellerId +
                ", Total: " + totalPrice +
                ", Status: " + status +
                ", Date: " + date;
    }
}
