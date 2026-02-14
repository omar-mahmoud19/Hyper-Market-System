package Inventory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class InventoryController {

    private final ProductManager productManager;
    private final DamageReportManager damageManager;
    private final NotificationManager notificationManager;
    private final SalesReturnManager returnManager;
    private final Scanner input = new Scanner(System.in);

    public InventoryController(ProductManager productManager,
                               DamageReportManager damageManager,
                               NotificationManager notificationManager,
                               SalesReturnManager returnManager) {
        this.productManager = productManager;
        this.damageManager = damageManager;
        this.notificationManager = notificationManager;
        this.returnManager = returnManager;

        checkNotifications();
    }

    private void checkNotifications() {
        System.out.println("🔔 Checking for alerts...");
        notificationManager.checkAllProducts();

        int unreadCount = notificationManager.getUnreadCount();
        if (unreadCount > 0) {
            System.out.println("⚠️  You have " + unreadCount + " unread notifications!");
        }
    }

    public void addProduct() {
        System.out.print("Enter product name: ");
        String name = input.nextLine();

        System.out.print("Enter product ID: ");
        String id = input.nextLine();

        System.out.print("Enter category: ");
        String category = input.nextLine();

        System.out.print("Enter price: ");
        double price = input.nextDouble();

        System.out.print("Enter quantity: ");
        int quantity = input.nextInt();
        input.nextLine();

        System.out.print("Enter expiry date (d/M/yyyy): ");
        String expiry = input.nextLine();

        System.out.print("Enter alert threshold: ");
        int threshold = input.nextInt();
        input.nextLine();

        System.out.print("Enter added by: ");
        String addedBy = input.nextLine();

        Product p = new Product(name, id, category, price, quantity,
                expiry, threshold, addedBy);
        productManager.addProduct(p);

        notificationManager.checkAllProducts();
    }

    public void updateProduct() {
        System.out.print("Enter product ID: ");
        String id = input.nextLine();

        Product p = productManager.searchProduct(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("What do you want to update?");
        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Quantity");
        System.out.println("4. Category");
        System.out.println("5. Expiry Date");
        System.out.println("6. Alert Threshold");
        int choice = input.nextInt();
        input.nextLine();

        switch (choice) {
            case 1 -> {
                System.out.print("New name: ");
                p.setName(input.nextLine());
            }
            case 2 -> {
                System.out.print("New price: ");
                p.setPrice(input.nextDouble());
                input.nextLine();
            }
            case 3 -> {
                System.out.print("New quantity: ");
                p.setQuantity(input.nextInt());
                input.nextLine();
            }
            case 4 -> {
                System.out.print("New category: ");
                p.setCategory(input.nextLine());
            }
            case 5 -> {
                System.out.print("New expiry date (d/M/yyyy): ");
                p.setExpiryDate(input.nextLine());
            }
            case 6 -> {
                System.out.print("New threshold: ");
                p.setAlertThreshold(input.nextInt());
                input.nextLine();
            }
            default -> {
                System.out.println("Invalid choice.");
                return;
            }
        }

        productManager.saveProducts();
        System.out.println("Product updated.");

        notificationManager.checkAllProducts();
    }

    public void deleteProduct() {
        System.out.print("Enter product ID to delete: ");
        String id = input.nextLine();

        boolean removed = productManager.deleteProduct(id);
        if (removed) System.out.println("Product deleted.");
        else System.out.println("Product not found.");
    }

    public void searchProduct() {
        System.out.print("Search by (1) Name or (2) ID: ");
        int choice = input.nextInt();
        input.nextLine();

        if (choice == 1) {
            System.out.print("Enter product name: ");
            String name = input.nextLine();
            List<Product> list = productManager.searchByName(name);
            list.forEach(System.out::println);
        } else {
            System.out.print("Enter product ID: ");
            String id = input.nextLine();
            Product p = productManager.searchProduct(id);
            System.out.println(p != null ? p : "Not found.");
        }
    }

    public void viewAll() {
        List<Product> list = productManager.getAllProducts();
        if (list.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        list.forEach(System.out::println);
    }

    public void showLowStock() {
        List<Product> low = productManager.getLowStockProducts();
        if (low.isEmpty()) {
            System.out.println("No low stock products.");
            return;
        }
        System.out.println("\n=== LOW STOCK PRODUCTS ===");
        low.forEach(System.out::println);
    }

    public void viewExpiredProducts() {
        List<Product> expired = productManager.getExpiredProducts();
        if (expired.isEmpty()) {
            System.out.println("No expired products.");
            return;
        }
        System.out.println("\n=== EXPIRED PRODUCTS ===");
        expired.forEach(System.out::println);
    }

    public void moveExpiredProductsToDamaged() {
        productManager.moveExpiredToDamaged();
        notificationManager.checkAllProducts();
    }

    public void addDamageReport() {
        System.out.print("Enter product ID: ");
        String id = input.nextLine();

        Product p = productManager.searchProduct(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Enter damaged quantity: ");
        int qty = input.nextInt();
        input.nextLine();

        if (qty > p.getQuantity()) {
            System.out.println("Not enough quantity in stock.");
            return;
        }

        System.out.print("Enter reason: ");
        String reason = input.nextLine();

        System.out.print("Enter date (d/M/yyyy): ");
        String date = input.nextLine();

        DamageReport r = new DamageReport(Integer.parseInt(id), qty, reason, date);
        damageManager.addReport(r);

        p.setQuantity(p.getQuantity() - qty);
        productManager.saveProducts();

        System.out.println("Damage recorded.");

        notificationManager.checkAllProducts();
    }

    public void viewDamageReports() {
        List<DamageReport> reports = damageManager.getAllReports();
        if (reports.isEmpty()) {
            System.out.println("No damage reports.");
            return;
        }
        System.out.println("\n=== DAMAGE REPORTS ===");
        reports.forEach(System.out::println);
    }

    public void searchDamageReport() {
        System.out.print("Enter product ID: ");
        int id = input.nextInt();
        input.nextLine();

        List<DamageReport> list = damageManager.searchReportsByProductID(id);
        if (list.isEmpty()) {
            System.out.println("No reports found.");
            return;
        }
        list.forEach(System.out::println);
    }

    public void deleteDamageReport() {
        System.out.print("Enter product ID: ");
        int id = input.nextInt();
        input.nextLine();

        System.out.print("Enter date: ");
        String date = input.nextLine();

        damageManager.deleteReport(id, date);
    }

    public void notificationsMenu() {
        while (true) {
            System.out.println("\n=== NOTIFICATIONS MENU ===");
            System.out.println("1. View All Notifications");
            System.out.println("2. View Unread Notifications");
            System.out.println("3. View Low Stock Alerts");
            System.out.println("4. View Expiry Alerts");
            System.out.println("5. Mark Notification as Read");
            System.out.println("6. Mark All as Read");
            System.out.println("7. Refresh Notifications");
            System.out.println("8. Clear Old Notifications");
            System.out.println("9. Back");
            System.out.print("Choose: ");

            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> notificationManager.displayAllNotifications();
                case 2 -> notificationManager.displayUnreadNotifications();
                case 3 -> {
                    List<Notification> low = notificationManager  // ✅ ضيف NotificationManager قبلها
                            .getNotificationsByType("LOW_STOCK");
                    System.out.println("\n=== LOW STOCK ALERTS ===");
                    low.forEach(n -> System.out.println(n.toDisplayString()));
                }
                case 4 -> {
                    List<Notification> expiry = notificationManager  // ✅
                            .getNotificationsByType("NEAR_EXPIRY");
                    List<Notification> expired = notificationManager  // ✅
                            .getNotificationsByType("EXPIRED");

                    System.out.println("\n=== EXPIRY ALERTS ===");
                    expiry.forEach(n -> System.out.println(n.toDisplayString()));
                    expired.forEach(n -> System.out.println(n.toDisplayString()));
                }
                case 5 -> {
                    System.out.print("Product ID: ");
                    String pid = input.nextLine();
                    System.out.print("Type (LOW_STOCK/NEAR_EXPIRY/EXPIRED): ");
                    String type = input.nextLine();
                    notificationManager.markAsRead(pid, type);
                    System.out.println("Marked as read.");
                }
                case 6 -> {
                    notificationManager.markAllAsRead();
                    System.out.println("All marked as read.");
                }
                case 7 -> {
                    notificationManager.checkAllProducts();
                    System.out.println("Notifications refreshed.");
                }
                case 8 -> {
                    System.out.print("Clear notifications older than (days): ");
                    int days = input.nextInt();
                    input.nextLine();
                    notificationManager.clearOldNotifications(days);
                    System.out.println("Old notifications cleared.");
                }
                case 9 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    public void returnsMenu() {
        while (true) {
            System.out.println("\n=== RETURNS MENU ===");
            System.out.println("1. Add New Return");
            System.out.println("2. View All Returns");
            System.out.println("3. View Pending Returns");
            System.out.println("4. Approve Return");
            System.out.println("5. Reject Return");
            System.out.println("6. Search Return");
            System.out.println("7. View Statistics");
            System.out.println("8. Delete Return");
            System.out.println("9. Back");
            System.out.print("Choose: ");

            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1 -> addReturn();
                case 2 -> returnManager.displayAllReturns();
                case 3 -> returnManager.displayPendingReturns();
                case 4 -> approveReturn();
                case 5 -> rejectReturn();
                case 6 -> searchReturn();
                case 7 -> returnManager.displayStatistics();
                case 8 -> deleteReturn();
                case 9 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addReturn() {
        System.out.print("Product ID: ");
        String productID = input.nextLine();

        System.out.print("Quantity: ");
        int quantity = input.nextInt();
        input.nextLine();

        System.out.print("Reason: ");
        String reason = input.nextLine();

        System.out.print("Customer Name: ");
        String customerName = input.nextLine();

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("d/M/yyyy"));

        returnManager.addReturn(productID, quantity, reason, customerName, date);
    }

    private void approveReturn() {
        System.out.print("Return ID: ");
        String returnID = input.nextLine();

        returnManager.approveReturn(returnID);

        notificationManager.checkAllProducts();
    }

    private void rejectReturn() {
        System.out.print("Return ID: ");
        String returnID = input.nextLine();

        returnManager.rejectReturn(returnID);
    }

    private void searchReturn() {
        System.out.print("Return ID: ");
        String returnID = input.nextLine();

        var result = returnManager.searchReturn(returnID);
        if (result != null) {
            System.out.println("\n" + result.toDisplayString());
        } else {
            System.out.println("Return not found.");
        }
    }

    private void deleteReturn() {
        System.out.print("Return ID: ");
        String returnID = input.nextLine();

        returnManager.deleteReturn(returnID);
    }
}