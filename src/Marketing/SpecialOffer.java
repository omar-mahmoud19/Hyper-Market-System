package Marketing;

public class SpecialOffer {

    private final String productId;
    private final double discountPercent;
    private final String expiryDate;
    private final String description; 

    public SpecialOffer(String productId, double discountPercent, String expiryDate, String description) {
        this.productId = productId;
        this.discountPercent = discountPercent;
        this.expiryDate = expiryDate;
        this.description = description;
    }

    public String getProductId() { return productId; }
    public double getDiscountPercent() { return discountPercent; }
    public String getExpiryDate() { return expiryDate; }
    public String getDescription() { return description; } 

    @Override
    public String toString() {
        return String.format(
                "Product ID: %s                | Discount:  %.1f%%             | Expiry:                %s              | Description:              %s     ",
                productId, discountPercent, expiryDate, description);
    }
}
