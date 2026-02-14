package Inventory;


import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class NotificationManager {

    private static final String FILE_NAME = "src/data/notifications.txt";
    private final ProductManager productManager;
    private final List<Notification> notifications = new ArrayList<>();

    public NotificationManager(ProductManager productManager) {
        this.productManager = productManager;
        loadNotifications();
    }



    private void loadNotifications() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Notification notif = Notification.fromString(line);
                if (notif != null) {
                    notifications.add(notif);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading notifications: " + e.getMessage());
        }
    }

    private void saveNotifications() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Notification notif : notifications) {
                bw.write(notif.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving notifications: " + e.getMessage());
        }
    }

    public void checkAllProducts() {
        List<Product> products = productManager.getAllProducts();
        String today = LocalDate.now().format(
                DateTimeFormatter.ofPattern("d/M/yyyy"));

        for (Product product : products) {
            checkLowStock(product, today);
            checkExpiry(product, today);
        }

        saveNotifications();
    }

    private void checkLowStock(Product product, String date) {
        if (product.getQuantity() <= product.getAlertThreshold()) {

            if (!notificationExists("LOW_STOCK", product.getProductID())) {
                String message = "Low stock! Only " + product.getQuantity() +
                        " units left (Threshold: " +
                        product.getAlertThreshold() + ")";

                Notification notif = new Notification(
                        "LOW_STOCK",
                        product.getProductID(),
                        product.getName(),
                        message,
                        date
                );

                notifications.add(notif);
                System.out.println("⚠️  ALERT: " + message + " - " + product.getName());
            }
        } else {
            removeNotification("LOW_STOCK", product.getProductID());
        }
    }

    private void checkExpiry(Product product, String today) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
            LocalDate expiryDate = LocalDate.parse(product.getExpiryDate(), formatter);
            LocalDate todayDate = LocalDate.now();

            long daysUntilExpiry = ChronoUnit.DAYS.between(todayDate, expiryDate);

            if (daysUntilExpiry < 0) {
                if (!notificationExists("EXPIRED", product.getProductID())) {
                    String message = "Product EXPIRED on " + product.getExpiryDate();

                    Notification notif = new Notification(
                            "EXPIRED",
                            product.getProductID(),
                            product.getName(),
                            message,
                            today
                    );

                    notifications.add(notif);
                    System.out.println("🚫 ALERT: " + message + " - " + product.getName());
                }
            }
            else if (daysUntilExpiry <= 30) {
                if (!notificationExists("NEAR_EXPIRY", product.getProductID())) {
                    String message = "Product expires in " + daysUntilExpiry +
                            " days (" + product.getExpiryDate() + ")";

                    Notification notif = new Notification(
                            "NEAR_EXPIRY",
                            product.getProductID(),
                            product.getName(),
                            message,
                            today
                    );

                    notifications.add(notif);
                    System.out.println("⏰ ALERT: " + message + " - " + product.getName());
                }
            } else {
                removeNotification("NEAR_EXPIRY", product.getProductID());
            }

        } catch (Exception e) {
            System.out.println("Error checking expiry for " +
                    product.getName() + ": " + e.getMessage());
        }
    }

    private boolean notificationExists(String type, String productID) {
        for (Notification notif : notifications) {
            if (notif.getType().equals(type) &&
                    notif.getProductID().equals(productID) &&
                    !notif.isRead()) {
                return true;
            }
        }
        return false;
    }

    private void removeNotification(String type, String productID) {
        notifications.removeIf(n ->
                n.getType().equals(type) &&
                        n.getProductID().equals(productID) &&
                        !n.isRead()
        );
    }

    public List<Notification> getAllNotifications() {
        return new ArrayList<>(notifications);
    }

    public List<Notification> getUnreadNotifications() {
        List<Notification> unread = new ArrayList<>();
        for (Notification notif : notifications) {
            if (!notif.isRead()) {
                unread.add(notif);
            }
        }
        return unread;
    }

    public List<Notification> getNotificationsByType(String type) {
        List<Notification> filtered = new ArrayList<>();
        for (Notification notif : notifications) {
            if (notif.getType().equals(type)) {
                filtered.add(notif);
            }
        }
        return filtered;
    }

    public void markAsRead(String productID, String type) {
        for (Notification notif : notifications) {
            if (notif.getProductID().equals(productID) &&
                    notif.getType().equals(type)) {
                notif.markAsRead();
            }
        }
        saveNotifications();
    }

    public void markAllAsRead() {
        for (Notification notif : notifications) {
            notif.markAsRead();
        }
        saveNotifications();
    }

    public void clearOldNotifications(int daysOld) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
        LocalDate cutoffDate = LocalDate.now().minusDays(daysOld);

        notifications.removeIf(notif -> {
            try {
                LocalDate notifDate = LocalDate.parse(notif.getDate(), formatter);
                return notifDate.isBefore(cutoffDate) && notif.isRead();
            } catch (Exception e) {
                return false;
            }
        });

        saveNotifications();
    }

    public int getUnreadCount() {
        int count = 0;
        for (Notification notif : notifications) {
            if (!notif.isRead()) {
                count++;
            }
        }
        return count;
    }

    public void displayAllNotifications() {
        if (notifications.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }

        System.out.println("\n========== NOTIFICATIONS ==========");
        for (Notification notif : notifications) {
            System.out.println(notif.toDisplayString());
        }
        System.out.println("===================================\n");
    }

    public void displayUnreadNotifications() {
        List<Notification> unread = getUnreadNotifications();

        if (unread.isEmpty()) {
            System.out.println("No unread notifications.");
            return;
        }

        System.out.println("\n========== UNREAD NOTIFICATIONS ==========");
        for (Notification notif : unread) {
            System.out.println(notif.toDisplayString());
        }
        System.out.println("==========================================\n");
    }
}