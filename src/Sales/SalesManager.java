package sales;
// io imports
import java.io.FileWriter;
import java.io.IOException;
// Utils imports
import java.util.ArrayList;
import Utils.FileManager;

public class SalesManager {

    private final ArrayList<SalesOrder> orders = new ArrayList<>();
    private final ArrayList<Product> products = new ArrayList<>();

    public SalesManager() {
        loadProductsFromFile("src/data/orders.txt");
    }

    private void loadProductsFromFile(String filePath) {
        ArrayList<String> lines = FileManager.readFromFile(filePath);

        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length == 4) {
                try {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    int qty = Integer.parseInt(parts[3].trim());

                    products.add(new Product(id, name, price, qty));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid line in products file: " + line);
                }
            }
        }
    }

    public void addOrder(SalesOrder o) {
        orders.add(o);
        saveOrdersToFile();
    }

    public void cancelOrder(String orderId) {
        for (SalesOrder o : orders) {
            if (o.getOrderId().equals(orderId)) {
                o.cancelOrder();
                break;
            }
        }
        saveOrdersToFile();
    }

    public ArrayList<SalesOrder> getOrders() {
        return orders;
    }

    public void listOrders() {
        for (SalesOrder o : orders) {
            System.out.println(o);
        }
    }

    private void saveOrdersToFile() {
        try (FileWriter fw = new FileWriter("orders.txt")) {
            for (SalesOrder o : orders) {
                fw.write(o.toString() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Product> getAllProducts() {
        return products;
    }
}
