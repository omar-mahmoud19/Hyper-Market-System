package sales;
// User imports
import User.User;
// Utils imports
import java.util.ArrayList;

public class Seller {

    private final String id;
    private final String name;

    public Seller(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public Seller(User currentUser) {
        this.id = String.valueOf(currentUser.getId());
        this.name = currentUser.getName();
    }

    public ArrayList<Product> searchProduct(String keyword, ArrayList<Product> products) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }

    public ArrayList<Product> listProducts(ArrayList<Product> products) {
        return new ArrayList<>(products);
    }

    public void createOrder(SalesOrder o, SalesManager manager) {
        manager.addOrder(o);
    }

    public void cancelOrder(String orderId, SalesManager manager) {
        manager.cancelOrder(orderId);
    }

    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "Seller: " + name + " (ID: " + id + ")";
    }
}
