package Inventory;
import java.io.*;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ProductManager {

    private static final String FILE_NAME = "src/data/products.txt";
    private static final String DAMAGED_FILE = "src/data/damagedItems.txt";

    private final List<Product> products = new ArrayList<>();

    public ProductManager() {
        loadProducts();
    }

    private void loadProducts() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 8) {
                    Product p = new Product(
                            parts[0], parts[1], parts[2],
                            Double.parseDouble(parts[3]),
                            Integer.parseInt(parts[4]),
                            parts[5],
                            Integer.parseInt(parts[6]),
                            parts[7]
                    );
                    products.add(p);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
    }

    public void saveProducts() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Product p : products) {
                bw.write(p.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }

    public void addProduct(Product p) {
        if (searchProduct(p.getProductID()) != null) {
            System.out.println("Error: Product ID already exists!");
            return;
        }
        products.add(p);
        saveProducts();
        System.out.println("Product added successfully.");
    }

    public Product searchProduct(String productID) {
        for (Product p : products) {
            if (p.getProductID().equals(productID)) {
                return p;
            }
        }
        return null;
    }

    public boolean deleteProduct(String productID) {
        Iterator<Product> it = products.iterator();

        while (it.hasNext()) {
            Product p = it.next();

            if (p.getProductID().equals(productID)) {
                it.remove();
                saveProducts();
                System.out.println("Product deleted successfully.");
                return true;
            }
        }

        System.out.println("Product not found.");
        return false;
    }

    public boolean updateProduct(String productID, String name, String category,
                                 double price, int quantity, String expiryDate,
                                 int alertThreshold, String addedBy) {

        for (Product p : products) {
            if (p.getProductID().equals(productID)) {

                p.setName(name);
                p.setCategory(category);
                p.setPrice(price);
                p.setQuantity(quantity);
                p.setExpiryDate(expiryDate);
                p.setAlertThreshold(alertThreshold);
                p.setAddedBy(addedBy);

                saveProducts();
                System.out.println("Product updated successfully.");
                return true;
            }
        }

        System.out.println("Product not found.");
        return false;
    }

    public void displayAll() {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        for (Product p : products) {
            System.out.println(p);
        }
    }

    public List<Product> getLowStockProducts() {
        List<Product> low = new ArrayList<>();

        for (Product p : products) {
            if (p.getQuantity() <= p.getAlertThreshold()) {
                low.add(p);
            }
        }
        return low;
    }

    public List<Product> getExpiredProducts() {
        List<Product> expired = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");

        for (Product p : products) {
            LocalDate expDate = LocalDate.parse(p.getExpiryDate(), formatter);
            if (expDate.isBefore(LocalDate.now())) {
                expired.add(p);
            }
        }
        return expired;
    }

    public void moveExpiredToDamaged() {

        List<Product> expired = getExpiredProducts();
        if (expired.isEmpty()) {
            System.out.println("No expired products.");
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DAMAGED_FILE, true))) {

            for (Product p : expired) {
                bw.write(p.toString());
                bw.newLine();
                products.remove(p);
            }

            saveProducts();
            System.out.println("Expired products moved to damagedItems.txt");

        } catch (IOException e) {
            System.out.println("Error moving expired products: " + e.getMessage());
        }
    }

    public List<Product> searchByName(String name) {
        List<Product> result = new ArrayList<>();

        for (Product p : products) {
            if (p.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(p);
            }
        }

        return result;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }
}