package Inventory;

import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SalesReturnManager {

    private static final String FILE_NAME = "src/data/returns.txt";
    private final ProductManager productManager;
    private final List<SalesReturn> returns = new ArrayList<>();
    private int nextReturnID = 1;

    public SalesReturnManager(ProductManager productManager) {
        this.productManager = productManager;
        loadReturns();
    }

    private void loadReturns() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                SalesReturn sr = SalesReturn.fromString(line);
                if (sr != null) {
                    returns.add(sr);

                    try {
                        int id = Integer.parseInt(sr.getReturnID().substring(3));
                        if (id >= nextReturnID) {
                            nextReturnID = id + 1;
                        }
                    } catch (Exception e) {
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading returns: " + e.getMessage());
        }
    }

    private void saveReturns() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (SalesReturn sr : returns) {
                bw.write(sr.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving returns: " + e.getMessage());
        }
    }

    private String generateReturnID() {
        return String.format("RET%03d", nextReturnID++);
    }

    public boolean addReturn(String productID, int quantity, String reason,
                             String customerName, String date) {

        Product product = productManager.searchProduct(productID);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }

        String returnID = generateReturnID();

        SalesReturn salesReturn = new SalesReturn(
                returnID,
                productID,
                product.getName(),
                quantity,
                reason,
                customerName,
                date
        );

        returns.add(salesReturn);
        saveReturns();

        System.out.println("Return request created: " + returnID);
        System.out.println("Status: PENDING");
        return true;
    }

    public boolean approveReturn(String returnID) {
        for (SalesReturn sr : returns) {
            if (sr.getReturnID().equals(returnID)) {

                if (!sr.getStatus().equals("PENDING")) {
                    System.out.println("Return already processed.");
                    return false;
                }

                sr.approve();

                Product product = productManager.searchProduct(sr.getProductID());
                if (product != null) {
                    product.setQuantity(product.getQuantity() + sr.getQuantity());
                    productManager.saveProducts();

                    System.out.println("✓ Return approved: " + returnID);
                    System.out.println("✓ Added " + sr.getQuantity() +
                            " units back to inventory");
                }

                saveReturns();
                return true;
            }
        }

        System.out.println("Return not found.");
        return false;
    }

    public boolean rejectReturn(String returnID) {
        for (SalesReturn sr : returns) {
            if (sr.getReturnID().equals(returnID)) {

                if (!sr.getStatus().equals("PENDING")) {
                    System.out.println("Return already processed.");
                    return false;
                }

                sr.reject();
                saveReturns();

                System.out.println("✗ Return rejected: " + returnID);
                return true;
            }
        }

        System.out.println("Return not found.");
        return false;
    }

    public List<SalesReturn> getAllReturns() {
        return new ArrayList<>(returns);
    }

    public List<SalesReturn> getPendingReturns() {
        List<SalesReturn> pending = new ArrayList<>();
        for (SalesReturn sr : returns) {
            if (sr.getStatus().equals("PENDING")) {
                pending.add(sr);
            }
        }
        return pending;
    }

    public List<SalesReturn> getReturnsByStatus(String status) {
        List<SalesReturn> filtered = new ArrayList<>();
        for (SalesReturn sr : returns) {
            if (sr.getStatus().equalsIgnoreCase(status)) {
                filtered.add(sr);
            }
        }
        return filtered;
    }

    public List<SalesReturn> getReturnsByProduct(String productID) {
        List<SalesReturn> filtered = new ArrayList<>();
        for (SalesReturn sr : returns) {
            if (sr.getProductID().equals(productID)) {
                filtered.add(sr);
            }
        }
        return filtered;
    }

    public SalesReturn searchReturn(String returnID) {
        for (SalesReturn sr : returns) {
            if (sr.getReturnID().equals(returnID)) {
                return sr;
            }
        }
        return null;
    }

    public boolean deleteReturn(String returnID) {
        Iterator<SalesReturn> it = returns.iterator();
        while (it.hasNext()) {
            SalesReturn sr = it.next();
            if (sr.getReturnID().equals(returnID)) {
                it.remove();
                saveReturns();
                System.out.println("Return deleted: " + returnID);
                return true;
            }
        }

        System.out.println("Return not found.");
        return false;
    }

    public void displayAllReturns() {
        if (returns.isEmpty()) {
            System.out.println("No returns found.");
            return;
        }

        System.out.println("\n========== ALL RETURNS ==========");
        for (SalesReturn sr : returns) {
            System.out.println(sr.toDisplayString());
            System.out.println("----------------------------");
        }
    }

    public void displayPendingReturns() {
        List<SalesReturn> pending = getPendingReturns();

        if (pending.isEmpty()) {
            System.out.println("No pending returns.");
            return;
        }

        System.out.println("\n========== PENDING RETURNS ==========");
        for (SalesReturn sr : pending) {
            System.out.println(sr.toDisplayString());
            System.out.println("----------------------------");
        }
    }

    public void displayStatistics() {
        int total = returns.size();
        int pending = getPendingReturns().size();
        int approved = getReturnsByStatus("APPROVED").size();
        int rejected = getReturnsByStatus("REJECTED").size();

        System.out.println("\n========== RETURN STATISTICS ==========");
        System.out.println("Total Returns: " + total);
        System.out.println("Pending: " + pending);
        System.out.println("Approved: " + approved);
        System.out.println("Rejected: " + rejected);
        System.out.println("=======================================\n");
    }
}