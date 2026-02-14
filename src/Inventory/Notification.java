package Inventory;

public class Notification {
    private final String type;
    private final String productID;
    private final String productName;
    private final String message;
    private final String date;
    private boolean isRead;

    public Notification(String type, String productID, String productName,
                        String message, String date) {
        this.type = type;
        this.productID = productID;
        this.productName = productName;
        this.message = message;
        this.date = date;
        this.isRead = false;
    }

    public String getType() { return type; }
    public String getProductID() { return productID; }
    public String getProductName() { return productName; }
    public String getMessage() { return message; }
    public String getDate() { return date; }
    public boolean isRead() { return isRead; }

    public void markAsRead() { this.isRead = true; }

    @Override
    public String toString() {
        return type + "," + productID + "," + productName + "," +
                message + "," + date + "," + isRead;
    }

    public String toDisplayString() {
        String status = isRead ? "[READ]" : "[UNREAD]";
        return status + " [" + type + "] " + productName +
                " (" + productID + "): " + message + " - " + date;
    }

    public static Notification fromString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 6) return null;

        Notification notif = new Notification(
                parts[0], parts[1], parts[2], parts[3], parts[4]
        );
        notif.isRead = Boolean.parseBoolean(parts[5]);
        return notif;
    }
}