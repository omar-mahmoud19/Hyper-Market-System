package Marketing;
// Sales imports
import sales.*; 
// Utils imports
import java.util.ArrayList;
import Utils.FileManager;

public class MarketingController {

    private final ArrayList<Product> products;
    private final ArrayList<SpecialOffer> offers;
    private final ArrayList<ProductReport> productReports;

    public MarketingController() {
        offers = new ArrayList<>();
        productReports = new ArrayList<>();
        products = new ArrayList<>();

        loadProductsFromFile("src/data/offers.txt");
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

    public ArrayList<Product> getAllProducts() {
        return products; 
    }

    public ProductReport makeProductReport(ArrayList<Product> products, String title) {
        ArrayList<String> lines = new ArrayList<>();
        for (Product p : products) {
            lines.add("ID: " + p.getId() + ", Name: " + p.getName() + ", Qty: " + p.getQuantity() + ", Price: " + p.getPrice());
        }
        ProductReport report = new ProductReport(title, lines);
        productReports.add(report);
        FileManager.appendToFile("product_reports.txt", report.toString());
        return report;
    }

    public SpecialOffer makeSpecialOffer(Product product, double discountPercent, String expiryDate, String description) {
        SpecialOffer offer = new SpecialOffer(product.getId(), discountPercent, expiryDate, description);
        offers.add(offer);
        FileManager.appendToFile("offers.txt", offer.toString());
        return offer;
    }

    public ArrayList<Product> searchProducts(String keyword, ArrayList<Product> allProducts) {
        ArrayList<Product> results = new ArrayList<>();
        for (Product p : allProducts) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(p);
            }
        }
        return results;
    }

    public ArrayList<SpecialOffer> getOffers() {
        return offers;
    }

    public ArrayList<ProductReport> getProductReports() {
        return productReports;
    }

    public void saveReport(ReportManager reportManager) {
        FileManager.appendToFile("reports.txt", reportManager.toString());
    }
}
