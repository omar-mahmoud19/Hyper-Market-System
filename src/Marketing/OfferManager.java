package Marketing;
// Utils imports
import java.util.ArrayList;
import Utils.FileManager;

public class OfferManager {

    private final String path = "offers.txt";

    public void saveOffer(SpecialOffer offer) {
        FileManager.appendToFile(path, offer.toString());
    }

    public ArrayList<SpecialOffer> listOffers() {
        ArrayList<String> lines = FileManager.readFromFile(path);
        ArrayList<SpecialOffer> offers = new ArrayList<>();
        for (String l : lines) {
     
            String[] parts = l.split("\\|");
            if(parts.length >= 3){
                String productId = parts[0].replace("Product ID:", "").trim();
                double discount = Double.parseDouble(parts[1].replace("Discount:", "").replace("%","").trim());
                String expiry = parts[2].replace("Expiry:", "").trim();
                String description = (parts.length >= 4) ? parts[3].replace("Description:", "").trim() : "";

                offers.add(new SpecialOffer(productId, discount, expiry, description));
            }
        }
        return offers;
    }
}
