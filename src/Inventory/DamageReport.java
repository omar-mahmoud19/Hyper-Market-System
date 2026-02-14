package Inventory;

public class DamageReport {
    private final int productID;
    private int quantity;
    private String reason;
    private String date;

    public DamageReport(int productID, int quantity, String reason, String date) {
        this.productID = productID;
        this.quantity = quantity;
        this.reason = reason;
        this.date = date;
    }

    public int getProductID() {
        return productID;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getDate() {
        return date;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return productID + "," + quantity + "," + reason + "," + date;
    }
}