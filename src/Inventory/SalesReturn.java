package Inventory;

    public class SalesReturn {
    private final String returnID;
    private final String productID;
    private final String productName;
    private final int quantity;
    private final String reason;
    private final String customerName;
    private final String date;
    private String status;

    public SalesReturn(String returnID, String productID, String productName,
                       int quantity, String reason, String customerName, String date) {
        this.returnID = returnID;
        this.productID = productID;
        this.productName = productName;
        this.quantity = quantity;
        this.reason = reason;
        this.customerName = customerName;
        this.date = date;
        this.status = "PENDING";
    }

    public String getReturnID() { return returnID; }
    public String getProductID() { return productID; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public String getCustomerName() { return customerName; }
    public String getDate() { return date; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
    public void approve() { this.status = "APPROVED"; }
    public void reject() { this.status = "REJECTED"; }

    @Override
    public String toString() {
        return returnID + "," + productID + "," + productName + "," +
                quantity + "," + reason + "," + customerName + "," +
                date + "," + status;
    }

    public String toDisplayString() {
        return "Return ID: " + returnID + "\n" +
                "Product: " + productName + " (" + productID + ")\n" +
                "Quantity: " + quantity + "\n" +
                "Reason: " + reason + "\n" +
                "Customer: " + customerName + "\n" +
                "Date: " + date + "\n" +
                "Status: " + status + "\n";
    }

    public static SalesReturn fromString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 8) return null;

        SalesReturn sr = new SalesReturn(
                parts[0], parts[1], parts[2],
                Integer.parseInt(parts[3]),
                parts[4], parts[5], parts[6]
        );
        sr.setStatus(parts[7]);
        return sr;
    }
}